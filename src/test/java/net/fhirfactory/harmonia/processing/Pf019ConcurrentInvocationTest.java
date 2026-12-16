package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-019 verifies actual overlapping execution with one shared registry and invoker. */
class Pf019ConcurrentInvocationTest {

    /** PF-019-01 overlaps four quoted A-D echoes through one shared registered function. */
    @Test
    @DisplayName("PF-019-01 Overlap shared invocations")
    void pf019_01_overlapCalls() throws Exception {
        RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        registry.register(function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
        Map<String, Call> calls = callsById(Map.of("A", Fixtures.FUNCTION, "B", Fixtures.FUNCTION,
                "C", Fixtures.FUNCTION, "D", Fixtures.FUNCTION));
        long deadline = deadline();
        RoundObservations observations = new RoundObservations();
        function.result = values -> values.get(0);
        function.inExecute = observeInsideExecute(observations, deadline);
        Map<String, Outcome> outcomes = runRound(calls, registry, invoker,
                Map.of(Fixtures.FUNCTION, function), observations.barrier, deadline);

        Set<String> ids = Set.of("A", "B", "C", "D");
        assertEquals(ids, observations.barrierIds.get());
        assertEquals(ids, observations.preArguments.keySet());
        assertEquals(ids, observations.postArguments.keySet());
        assertEquals(ids, observations.immutableSnapshots.keySet());
        assertEquals(4, function.entries.get());
        assertEquals(4, function.acceptedCalls.get());
        assertEquals(4, function.attemptedReturns.size());
        assertEquals(4, function.returnObservations.size());
        assertEquals(4, identitySetSize(function.received));
        for (String id : ids) {
            Call call = calls.get(id);
            String json = quote(id);
            List<Fixtures.Pair> expectedArguments = List.of(new Fixtures.Pair(0, json));
            Outcome outcome = outcomes.get(id);
            assertEquals(id, outcome.id(), "collected worker outcome ID");
            assertSame(function, outcome.resolvedFunction(), "resolved implementation for " + id);
            assertNull(outcome.failure(), "unexpected invocation failure for " + id);
            assertEquals(json, outcome.result(), "exact return for " + id);
            assertEquals(expectedArguments, observations.preArguments.get(id), "pre-barrier arguments for " + id);
            assertEquals(expectedArguments, observations.postArguments.get(id), "post-barrier arguments for " + id);
            Fixtures.assertImmutable(call.beforeImage(), observations.immutableSnapshots.get(id));
            assertEquals(call.beforeImage(), Fixtures.pairs(call.caller()), "caller map changed for " + id);
            assertEquals(1, countArguments(function.observedArguments, expectedArguments), "entry count for " + id);
            assertEquals(1, countArguments(function.acceptedArguments, expectedArguments), "accepted-call count for " + id);
            assertEquals(1, countReturns(function.returnObservations, expectedArguments), id);
            assertEquals(json, returnFor(function.returnObservations, expectedArguments), id);
        }
        for (int i = 0; i < function.received.size(); i++) {
            for (int j = i + 1; j < function.received.size(); j++) {
                assertNotSame(function.received.get(i), function.received.get(j));
            }
        }
    }

    /** PF-019-02 overlaps versioned calls, isolates D's malformed return, then reruns all four with D corrected. */
    @Test
    @DisplayName("PF-019-02 Verify versioned overlapping invocation outcomes")
    void pf019_02_versionedOverlapAndCorrectedRound() throws Exception {
        Topic v1 = new Topic("pay/v1");
        Topic v2 = new Topic("pay/v2");
        var globalEntries = new AtomicInteger();
        RecordingFunction functionV1 = new RecordingFunction(Fixtures.defaultDefinition("pay/v1",
                Map.of(0, Fixtures.PARAMETER), SerialisationFormat.JSON), globalEntries);
        RecordingFunction functionV2 = new RecordingFunction(Fixtures.defaultDefinition("pay/v2",
                Map.of(0, Fixtures.PARAMETER), SerialisationFormat.JSON), globalEntries);
        AtomicBoolean rejectD = new AtomicBoolean(true);
        functionV1.result = values -> quote("v1" + identifier(values.get(0)));
        functionV2.result = values -> {
            String id = identifier(values.get(0));
            return id.equals("D") && rejectD.get() ? "{" : quote("v2" + id);
        };
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        registry.register(functionV1);
        registry.register(functionV2);
        assertEquals(0, globalEntries.get());
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
        Map<String, Topic> assignments = Map.of("A", v1, "B", v2, "C", v1, "D", v2);

        int v1EntriesBefore = functionV1.entries.get();
        int v2EntriesBefore = functionV2.entries.get();
        int v1AcceptedBefore = functionV1.acceptedCalls.get();
        int v2AcceptedBefore = functionV2.acceptedCalls.get();
        int v1ObservedBefore = functionV1.observedArguments.size();
        int v2ObservedBefore = functionV2.observedArguments.size();
        int v1ReturnsBefore = functionV1.returnObservations.size();
        int v2ReturnsBefore = functionV2.returnObservations.size();
        long firstDeadline = deadline();
        RoundObservations firstObservations = new RoundObservations();
        functionV1.inExecute = observeInsideExecute(firstObservations, firstDeadline);
        functionV2.inExecute = observeInsideExecute(firstObservations, firstDeadline);
        Map<String, Call> firstCalls = callsById(assignments);
        Map<String, Outcome> firstOutcomes = runRound(firstCalls, registry, invoker,
                Map.of(v1, functionV1, v2, functionV2), firstObservations.barrier, firstDeadline);

        Set<String> ids = Set.of("A", "B", "C", "D");
        assertEquals(4, globalEntries.get());
        assertEquals(ids, firstObservations.barrierIds.get());
        assertEquals(ids, firstObservations.preArguments.keySet());
        assertEquals(ids, firstObservations.postArguments.keySet());
        assertEquals(ids, firstObservations.immutableSnapshots.keySet());
        for (String id : ids) {
            Call call = firstCalls.get(id);
            RecordingFunction expectedFunction = id.equals("A") || id.equals("C") ? functionV1 : functionV2;
            List<Fixtures.Pair> expectedArguments = List.of(new Fixtures.Pair(0, quote(id)));
            Outcome outcome = firstOutcomes.get(id);
            assertEquals(id, outcome.id(), "initial outcome ID");
            assertSame(expectedFunction, outcome.resolvedFunction(), "resolved implementation for " + id);
            assertEquals(expectedArguments, firstObservations.preArguments.get(id), "pre-barrier arguments for " + id);
            assertEquals(expectedArguments, firstObservations.postArguments.get(id), "post-barrier arguments for " + id);
            Fixtures.assertImmutable(expectedArguments, firstObservations.immutableSnapshots.get(id));
            assertEquals(call.beforeImage(), Fixtures.pairs(call.caller()), "caller map changed for " + id);
            assertEquals(1, countArgumentsSince(expectedFunction, id.equals("A") || id.equals("C")
                    ? v1ObservedBefore : v2ObservedBefore, expectedArguments), "entry count for " + id);
            if (id.equals("D")) {
                assertTrue(outcome.failure() instanceof FunctionValidationException);
                FunctionValidationException failure = (FunctionValidationException) outcome.failure();
                Fixtures.assertDiagnostic(failure.getMessage(), "pay/v2", null, "{", quote("D"));
                assertTrue(Fixtures.hasCause(failure, jakarta.json.stream.JsonParsingException.class));
            } else {
                assertNull(outcome.failure(), "unexpected invocation failure for " + id);
                assertEquals(expectedVersionedReturn(id), outcome.result(), "exact result for " + id);
            }
        }
        assertEquals(2, functionV1.entries.get() - v1EntriesBefore);
        assertEquals(2, functionV2.entries.get() - v2EntriesBefore);
        assertEquals(2, functionV1.acceptedCalls.get() - v1AcceptedBefore);
        assertEquals(2, functionV2.acceptedCalls.get() - v2AcceptedBefore);
        assertEquals(2, functionV1.returnObservations.size() - v1ReturnsBefore);
        assertEquals(2, functionV2.returnObservations.size() - v2ReturnsBefore);
        assertEquals(quote("v1A"), returnForSince(functionV1, v1ReturnsBefore,
                List.of(new Fixtures.Pair(0, quote("A")))));
        assertEquals(quote("v1C"), returnForSince(functionV1, v1ReturnsBefore,
                List.of(new Fixtures.Pair(0, quote("C")))));
        assertEquals(quote("v2B"), returnForSince(functionV2, v2ReturnsBefore,
                List.of(new Fixtures.Pair(0, quote("B")))));
        assertEquals("{", returnForSince(functionV2, v2ReturnsBefore,
                List.of(new Fixtures.Pair(0, quote("D")))));

        rejectD.set(false);
        int v1EntriesSecond = functionV1.entries.get();
        int v2EntriesSecond = functionV2.entries.get();
        int v1AcceptedSecond = functionV1.acceptedCalls.get();
        int v2AcceptedSecond = functionV2.acceptedCalls.get();
        int v1ObservedSecond = functionV1.observedArguments.size();
        int v2ObservedSecond = functionV2.observedArguments.size();
        int v1ReturnsSecond = functionV1.returnObservations.size();
        int v2ReturnsSecond = functionV2.returnObservations.size();
        long secondDeadline = deadline();
        RoundObservations secondObservations = new RoundObservations();
        functionV1.inExecute = observeInsideExecute(secondObservations, secondDeadline);
        functionV2.inExecute = observeInsideExecute(secondObservations, secondDeadline);
        Map<String, Call> correctedCalls = callsById(assignments);
        Map<String, Outcome> correctedOutcomes = runRound(correctedCalls, registry, invoker,
                Map.of(v1, functionV1, v2, functionV2), secondObservations.barrier, secondDeadline);
        assertEquals(8, globalEntries.get());
        assertEquals(ids, secondObservations.barrierIds.get());
        assertEquals(ids, secondObservations.preArguments.keySet());
        assertEquals(ids, secondObservations.postArguments.keySet());
        assertEquals(ids, secondObservations.immutableSnapshots.keySet());
        for (String id : ids) {
            Call call = correctedCalls.get(id);
            RecordingFunction expectedFunction = id.equals("A") || id.equals("C") ? functionV1 : functionV2;
            List<Fixtures.Pair> expectedArguments = List.of(new Fixtures.Pair(0, quote(id)));
            Outcome outcome = correctedOutcomes.get(id);
            assertEquals(id, outcome.id(), "corrected outcome ID");
            assertSame(expectedFunction, outcome.resolvedFunction(), "corrected resolution for " + id);
            assertNull(outcome.failure(), "corrected round failed for " + id);
            assertEquals(expectedVersionedReturn(id), outcome.result(), "corrected exact return for " + id);
            assertEquals(expectedArguments, secondObservations.preArguments.get(id));
            assertEquals(expectedArguments, secondObservations.postArguments.get(id));
            Fixtures.assertImmutable(expectedArguments, secondObservations.immutableSnapshots.get(id));
            assertEquals(call.beforeImage(), Fixtures.pairs(call.caller()));
            assertEquals(1, countArgumentsSince(expectedFunction, id.equals("A") || id.equals("C")
                    ? v1ObservedSecond : v2ObservedSecond, expectedArguments), "corrected entry count for " + id);
        }
        assertEquals(2, functionV1.entries.get() - v1EntriesSecond);
        assertEquals(2, functionV2.entries.get() - v2EntriesSecond);
        assertEquals(2, functionV1.acceptedCalls.get() - v1AcceptedSecond);
        assertEquals(2, functionV2.acceptedCalls.get() - v2AcceptedSecond);
        assertEquals(2, functionV1.returnObservations.size() - v1ReturnsSecond);
        assertEquals(2, functionV2.returnObservations.size() - v2ReturnsSecond);
        for (String id : ids) {
            RecordingFunction function = id.equals("A") || id.equals("C") ? functionV1 : functionV2;
            int returnStart = id.equals("A") || id.equals("C") ? v1ReturnsSecond : v2ReturnsSecond;
            assertEquals(expectedVersionedReturn(id), returnForSince(function, returnStart,
                    List.of(new Fixtures.Pair(0, quote(id)))), "corrected per-ID return " + id);
        }
        assertTrue(firstObservations.activeIds.isEmpty(), "first round retained active worker IDs");
        assertTrue(secondObservations.activeIds.isEmpty(), "corrected round retained active worker IDs");
        assertEquals(4, functionV1.entries.get());
        assertEquals(4, functionV2.entries.get());
        assertEquals(4, functionV1.attemptedReturns.size());
        assertEquals(4, functionV2.attemptedReturns.size());
    }

    /** Creates four independent mutable callers with JSON-quoted IDs and captured before-images. */
    private static Map<String, Call> callsById(Map<String, Topic> assignments) {
        Map<String, Call> calls = new LinkedHashMap<>();
        for (String id : List.of("A", "B", "C", "D")) {
            Map<Integer, String> caller = Fixtures.defaultInput();
            caller.put(0, quote(id));
            calls.put(id, new Call(id, assignments.get(id), caller, Fixtures.beforeImage(caller)));
        }
        return calls;
    }

    /** Runs one four-worker round with a shared deadline and verifies bounded executor termination. */
    private static Map<String, Outcome> runRound(Map<String, Call> calls,
                                                  InMemoryProcessingFunctionRegistry registry,
                                                  DefaultProcessingFunctionInvoker invoker,
                                                  Map<Topic, RecordingFunction> expectedFunctions,
                                                  CyclicBarrier barrier, long deadline) throws Exception {
        ExecutorService workers = Executors.newFixedThreadPool(4);
        CountDownLatch gate = new CountDownLatch(1);
        Map<String, Future<Outcome>> futures = new LinkedHashMap<>();
        try {
            for (Call call : calls.values()) {
                futures.put(call.id(), workers.submit(() -> {
                    ProcessingFunction resolved = null;
                    String result = null;
                    Throwable failure = null;
                    try {
                        if (!gate.await(remaining(deadline), TimeUnit.NANOSECONDS)) {
                            throw new TimeoutException("concurrent worker start gate timed out");
                        }
                        resolved = registry.resolve(call.functionName());
                        if (resolved != expectedFunctions.get(call.functionName())) {
                            throw new AssertionError("wrong implementation resolved for " + call.id());
                        }
                        result = invoker.invoke(call.functionName(), call.caller());
                    } catch (Throwable observed) {
                        failure = observed;
                    }
                    return new Outcome(call.id(), resolved, result, failure);
                }));
            }
            gate.countDown();
            Map<String, Outcome> outcomes = new LinkedHashMap<>();
            for (Map.Entry<String, Future<Outcome>> entry : futures.entrySet()) {
                outcomes.put(entry.getKey(), entry.getValue().get(remaining(deadline), TimeUnit.NANOSECONDS));
            }
            return outcomes;
        } finally {
            long cleanupDeadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            gate.countDown();
            futures.values().forEach(future -> future.cancel(true));
            barrier.reset();
            workers.shutdownNow();
            boolean terminated = workers.awaitTermination(remainingOrZero(cleanupDeadline), TimeUnit.NANOSECONDS);
            if (!terminated) {
                workers.shutdownNow();
                terminated = workers.awaitTermination(remainingOrZero(cleanupDeadline), TimeUnit.NANOSECONDS);
            }
            if (!terminated || !workers.isTerminated()) {
                throw new AssertionError("concurrent worker pool did not terminate within the five-second cleanup budget");
            }
        }
    }

    /** Records each input, rendezvouses all four executions, then observes the same snapshot again. */
    private static java.util.function.Consumer<Map<Integer, String>> observeInsideExecute(
            RoundObservations observations, long deadline) {
        return snapshot -> {
            String value = snapshot.get(0);
            String id = value.substring(1, value.length() - 1);
            observations.preArguments.put(id, Fixtures.pairs(snapshot));
            observations.activeIds.add(id);
            try {
                observations.barrier.await(remaining(deadline), TimeUnit.NANOSECONDS);
            } catch (Exception failure) {
                throw new IllegalStateException("four-party execute overlap failed for " + id, failure);
            } finally {
                observations.activeIds.remove(id);
            }
            observations.immutableSnapshots.put(id, Fixtures.probe(snapshot, "8"));
            observations.postArguments.put(id, Fixtures.pairs(snapshot));
        };
    }

    /** Starts the round's single monotonic 30-second gate/barrier/future deadline. */
    private static long deadline() {
        return System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
    }

    /** Returns positive time remaining for one bounded wait or signals the shared round timeout. */
    private static long remaining(long deadline) throws TimeoutException {
        long remaining = deadline - System.nanoTime();
        if (remaining <= 0) {
            throw new TimeoutException("shared 30-second invocation deadline expired");
        }
        return remaining;
    }

    /** Computes remaining cleanup time without extending the single five-second budget. */
    private static long remainingOrZero(long deadline) {
        return Math.max(0, deadline - System.nanoTime());
    }

    /** Produces the exact JSON string literal used as a request ID and echo result. */
    private static String quote(String id) {
        return "\"" + id + "\"";
    }

    /** Extracts an A–D identifier from its controlled quoted JSON string. */
    private static String identifier(String quoted) {
        return quoted.substring(1, quoted.length() - 1);
    }

    /** Produces the required version-and-ID JSON string for the selected registration. */
    private static String expectedVersionedReturn(String id) {
        return quote((id.equals("A") || id.equals("C") ? "v1" : "v2") + id);
    }

    /** Counts distinct map identities rather than collapsing equal contents. */
    private static int identitySetSize(List<Map<Integer, String>> maps) {
        Set<Map<Integer, String>> identities = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        identities.addAll(maps);
        return identities.size();
    }

    /** Counts return attempts associated with one copied argument vector. */
    private static int countReturns(List<RecordingFunction.ReturnObservation> observations,
                                    List<Fixtures.Pair> arguments) {
        return (int) observations.stream().filter(observation -> observation.arguments().equals(arguments)).count();
    }

    /** Counts entry-time argument copies that match one invocation's exact key/value sequence. */
    private static int countArguments(List<List<Fixtures.Pair>> observations, List<Fixtures.Pair> expected) {
        return (int) observations.stream().filter(expected::equals).count();
    }

    /** Counts entry observations after a round boundary so repeated IDs remain distinguishable. */
    private static int countArgumentsSince(RecordingFunction function, int start,
                                           List<Fixtures.Pair> expected) {
        return countArguments(function.observedArguments.subList(start, function.observedArguments.size()), expected);
    }

    /** Finds the attempted result corresponding to one copied argument vector. */
    private static String returnFor(List<RecordingFunction.ReturnObservation> observations,
                                    List<Fixtures.Pair> arguments) {
        return observations.stream().filter(observation -> observation.arguments().equals(arguments))
                .findFirst().orElseThrow(() -> new AssertionError("missing return observation for " + arguments)).value();
    }

    /** Finds a per-ID return only within the current round's observation slice. */
    private static String returnForSince(RecordingFunction function, int start,
                                         List<Fixtures.Pair> arguments) {
        return returnFor(function.returnObservations.subList(start, function.returnObservations.size()), arguments);
    }

    /** Submitted request identity, exact Topic, mutable caller and independent pre-call contents. */
    private record Call(String id, Topic functionName, Map<Integer, String> caller,
                        List<Fixtures.Pair> beforeImage) {
    }

    /** Worker result retained by submitted ID, including exact resolution and expected failure details. */
    private record Outcome(String id, ProcessingFunction resolvedFunction, String result, Throwable failure) {
    }

    /** Thread-safe per-ID observations and the four-party active-ID barrier for one round. */
    private static final class RoundObservations {
        private final Set<String> activeIds = ConcurrentHashMap.newKeySet();
        private final AtomicReference<Set<String>> barrierIds = new AtomicReference<>();
        private final Map<String, List<Fixtures.Pair>> preArguments = new ConcurrentHashMap<>();
        private final Map<String, List<Fixtures.Pair>> postArguments = new ConcurrentHashMap<>();
        private final Map<String, List<Fixtures.Mutation>> immutableSnapshots = new ConcurrentHashMap<>();
        private final CyclicBarrier barrier = new CyclicBarrier(4,
                () -> barrierIds.set(Set.copyOf(activeIds)));
    }
}
