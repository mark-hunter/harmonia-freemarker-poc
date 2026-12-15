package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.core.Environment;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateDirectiveBody;
import freemarker.template.TemplateDirectiveModel;
import freemarker.template.TemplateModel;
import freemarker.template.TemplateModelException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * TF-014: concurrent execution.
 *
 * <p>FreeMarker documents that a {@link Configuration} and a {@link Template}, once fully set up and safely
 * published, may be used by several threads at once. Each {@code process} call gets its own {@link Environment}.
 * These vectors sample that guarantee under forced overlap. A sample cannot prove the absence of races for every
 * possible schedule.</p>
 *
 * <p>Overlap is made deterministic instead of being left to chance:</p>
 * <ol>
 *     <li>four tasks are submitted to a fixed pool of four workers and wait on a start gate;</li>
 *     <li>after the gate opens, each task calls the test-only {@code <@meet/>} directive from <em>inside</em>
 *     template processing. The directive waits on one shared four-party {@link CyclicBarrier}, so all four
 *     processing calls are in progress at the same moment;</li>
 *     <li>every wait (gate, barrier, futures) uses only the time remaining before one shared 30-second
 *     {@link System#nanoTime()} deadline.</li>
 * </ol>
 *
 * <p>There are no sleeps, no locks around processing and no assumptions about completion order. Cleanup
 * always releases the gate, cancels outstanding work, calls {@code shutdownNow()} and requires termination within
 * five seconds.</p>
 */
@DisplayName("TF-014 Concurrent execution")
class Tf014ConcurrentExecutionTest {

    private static final List<String> IDS = List.of("A", "B", "C", "D");
    private static final long DEADLINE_SECONDS = 30;
    private static final long TERMINATION_SECONDS = 5;

    /**
     * TF-014-01: one shared configuration. After the gate opens, each worker parses its own uniquely named source
     * ({@code <@meet/>${id}-X}, where X is the task's ID) and processes it with its own model and writer.
     */
    @Test
    @DisplayName("TF-014-01 Share configuration")
    void tf014_01_shareConfiguration() throws Exception {
        Configuration cfg = BaselineConfiguration.create();

        Map<String, Observation> results = runOverlapping("TF-014-01", (id, meet) -> {
            Template template = new Template("TF-014-01-" + id + ".ftl", "<@meet/>${id}-" + id, cfg);
            Map<String, Object> model = new HashMap<>();
            model.put("id", id);
            model.put("meet", meet);
            StringWriter out = new StringWriter();
            template.process(model, out);
            return new Observation(id, out.toString(), meet.visits(), template, template.getConfiguration(), List.of());
        });

        assertEquals(Set.copyOf(IDS), results.keySet(), "four distinct IDs, none missing");
        Set<Template> distinctTemplates = Collections.newSetFromMap(new IdentityHashMap<>());
        for (String id : IDS) {
            Observation observation = results.get(id);
            assertEquals(id, observation.id(), "result keyed by its own ID");
            assertEquals(1, observation.visits(), "meet visits for " + id);
            assertSame(cfg, observation.configuration(), "configuration for " + id);
            assertEquals(id + "-" + id, observation.output(), "output for " + id);
            distinctTemplates.add(observation.template());
        }
        assertEquals(4, distinctTemplates.size(), "four distinct template instances");
    }

    /**
     * TF-014-02: one template, parsed once before submission, is processed by all four workers at once.
     *
     * <p>{@code <#assign mine=id>} runs before the barrier and {@code mine} is read after it. If the namespace were
     * shared between concurrent calls, one task could see another task's value. Each task also has its own
     * {@code record} directive, so effects can be attributed to the task that caused them.</p>
     */
    @Test
    @DisplayName("TF-014-02 Share parsed template")
    void tf014_02_shareParsedTemplate() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-014-02.ftl",
                "<#assign mine=id><@meet/><@record id=mine qty=qty/>${mine}:${qty?c}", cfg);
        Map<String, Integer> quantities = Map.of("A", 1, "B", 2, "C", 3, "D", 4);

        Map<String, Observation> results = runOverlapping("TF-014-02", (id, meet) -> {
            RecordDirective record = new RecordDirective();
            Map<String, Object> model = new HashMap<>();
            model.put("id", id);
            model.put("qty", quantities.get(id));
            model.put("meet", meet);
            model.put("record", record);
            StringWriter out = new StringWriter();
            template.process(model, out);
            return new Observation(id, out.toString(), meet.visits(), template, template.getConfiguration(),
                    List.copyOf(record.acceptedPairs()));
        });

        assertEquals(Set.copyOf(IDS), results.keySet(), "four distinct IDs, none missing");
        for (String id : IDS) {
            Observation observation = results.get(id);
            int qty = quantities.get(id);
            assertEquals(id, observation.id(), "result keyed by its own ID");
            assertEquals(1, observation.visits(), "meet visits for " + id);
            assertSame(template, observation.template(), "template for " + id);
            assertSame(cfg, observation.configuration(), "configuration for " + id);
            assertEquals(id + ":" + qty, observation.output(), "output for " + id);
            assertEquals(List.of("(" + id + "," + qty + ")"), observation.recordedPairs(), "recorder for " + id);
        }
    }

    /**
     * Runs one task per ID on a fixed pool of four workers, forcing all four to overlap inside template processing.
     *
     * @param vectorId used in failure messages
     * @param body     the per-task work, given the task ID and its own {@link MeetDirective}
     * @return observations keyed by task ID, collected only after every future was inspected successfully
     * @throws AssertionError on timeout, broken barrier or unexpected worker exception, naming the affected ID, or
     *                        when the pool does not terminate within five seconds
     */
    private static Map<String, Observation> runOverlapping(String vectorId, TaskBody body) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(DEADLINE_SECONDS);
        CountDownLatch startGate = new CountDownLatch(1);
        CyclicBarrier barrier = new CyclicBarrier(IDS.size());
        ExecutorService executor = Executors.newFixedThreadPool(IDS.size());
        Map<String, Future<Observation>> futures = new LinkedHashMap<>();
        try {
            for (String id : IDS) {
                MeetDirective meet = new MeetDirective(id, barrier, deadline);
                futures.put(id, executor.submit(() -> {
                    if (!startGate.await(remainingNanos(deadline), TimeUnit.NANOSECONDS)) {
                        throw new TimeoutException(vectorId + " task " + id + " timed out at start gate");
                    }
                    return body.run(id, meet);
                }));
            }
            startGate.countDown();

            Map<String, Observation> results = new HashMap<>();
            for (Map.Entry<String, Future<Observation>> entry : futures.entrySet()) {
                String id = entry.getKey();
                try {
                    Observation previous = results.put(id,
                            entry.getValue().get(remainingNanos(deadline), TimeUnit.NANOSECONDS));
                    if (previous != null) {
                        fail(vectorId + " duplicate result for task " + id);
                    }
                } catch (TimeoutException e) {
                    fail(vectorId + " task " + id + " did not complete before the deadline", e);
                } catch (ExecutionException e) {
                    fail(vectorId + " task " + id + " failed: " + e.getCause(), e.getCause());
                }
            }
            return results;
        } finally {
            startGate.countDown();
            futures.values().forEach(future -> future.cancel(true));
            executor.shutdownNow();
            if (!executor.awaitTermination(TERMINATION_SECONDS, TimeUnit.SECONDS)) {
                fail(vectorId + " executor did not terminate within " + TERMINATION_SECONDS + " seconds");
            }
        }
    }

    /**
     * @return nanoseconds left before {@code deadline}. A zero or negative value makes the timed waits return at
     * once.
     */
    private static long remainingNanos(long deadline) {
        return deadline - System.nanoTime();
    }

    /**
     * The work one task performs after the start gate opens.
     */
    @FunctionalInterface
    private interface TaskBody {

        /**
         * @param id   the task's input ID
         * @param meet the task's own barrier directive, to bind as {@code meet}
         * @return what the task observed
         */
        Observation run(String id, MeetDirective meet) throws Exception;
    }

    /**
     * What one task observed, returned through its {@link Future}. {@code Future.get} makes it safely visible to
     * the test thread.
     *
     * @param id            the task's input ID
     * @param output        complete text written to the task's own writer
     * @param visits        number of times the task's {@code meet} directive was entered
     * @param template      the template instance the task processed
     * @param configuration that template's configuration
     * @param recordedPairs accepted pairs from the task's own recorder, empty when none was used
     */
    private record Observation(String id, String output, int visits, Template template,
                               Configuration configuration, List<String> recordedPairs) {
    }

    /**
     * Test-only directive {@code <@meet/>}: waits on a shared barrier from inside template processing so that all
     * parties are mid-processing at the same moment. It writes nothing and counts its own visits.
     *
     * <p>Each task has its own instance. Only the barrier and deadline are shared.</p>
     */
    private static final class MeetDirective implements TemplateDirectiveModel {

        private final String id;
        private final CyclicBarrier barrier;
        private final long deadline;
        private final AtomicInteger visits = new AtomicInteger();

        MeetDirective(String id, CyclicBarrier barrier, long deadline) {
            this.id = id;
            this.barrier = barrier;
            this.deadline = deadline;
        }

        /**
         * Counts the visit, then waits for all parties for at most the time remaining before the shared deadline.
         *
         * @throws TemplateModelException naming the task ID if the barrier times out, breaks or is interrupted
         */
        @Override
        public void execute(Environment environment, @SuppressWarnings("rawtypes") Map parameters,
                            TemplateModel[] loopVars, TemplateDirectiveBody body) throws TemplateModelException {
            visits.incrementAndGet();
            try {
                barrier.await(remainingNanos(deadline), TimeUnit.NANOSECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new TemplateModelException("meet interrupted for task " + id, e);
            } catch (BrokenBarrierException | TimeoutException e) {
                throw new TemplateModelException("meet barrier failed for task " + id, e);
            }
        }

        int visits() {
            return visits.get();
        }
    }
}
