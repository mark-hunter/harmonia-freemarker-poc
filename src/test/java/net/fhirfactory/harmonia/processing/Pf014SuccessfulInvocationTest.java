package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** PF-014 verifies successful return delivery and separates syntax from business meaning. */
class Pf014SuccessfulInvocationTest {

    /** PF-014-01 selects the exact registered function and executes it once. */
    @Test
    @DisplayName("PF-014-01 Trace successful invocation")
    void pf014_01_traceSuccess() {
        InMemoryProcessingFunctionRegistry directory = new InMemoryProcessingFunctionRegistry();
        List<String> events = new java.util.ArrayList<>();
        RecordingRegistry registry = new RecordingRegistry(directory, events);
        RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
        RecordingFunction decoy = new RecordingFunction(new ProcessingFunctionDefinition(new Topic("pay/v2"),
                "Pay invoice", Fixtures.DEFINITION.parameters(), Fixtures.RETURN));
        function.result = values -> "{\"paid\":" + values.get(0) + "}";
        function.afterEntry = ignored -> events.add("entry");
        function.afterReturnAttempt = ignored -> events.add("return-attempt");
        List<Fixtures.Mutation> immutableChecks = new java.util.ArrayList<>();
        @SuppressWarnings("unchecked")
        Map<Integer, String>[] passedSnapshot = new Map[1];
        function.inExecute = snapshot -> {
            passedSnapshot[0] = snapshot;
            immutableChecks.addAll(Fixtures.probe(snapshot, "8"));
        };
        registry.register(decoy);
        Fixtures.register(registry, function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
        Map<Integer, String> caller = Fixtures.defaultInput();
        List<Fixtures.Pair> before = Fixtures.beforeImage(caller);
        int entriesBefore = function.entries.get();
        int acceptedBefore = function.acceptedCalls.get();
        int returnsBefore = function.attemptedReturns.size();
        String result = invoker.invoke(Fixtures.FUNCTION, caller);
        events.add("caller-receipt");
        assertSame(function, directory.resolve(Fixtures.FUNCTION));
        assertSame(Fixtures.DEFINITION, directory.getDefinition(Fixtures.FUNCTION));
        assertEquals(List.of("resolve:pay/v1", "definition:pay/v1", "entry", "return-attempt", "caller-receipt"),
                events);
        Fixtures.assertImmutable(before, immutableChecks);
        assertEquals("{\"paid\":7}", result);
        assertEquals(1, function.entries.get() - entriesBefore);
        assertEquals(1, function.acceptedCalls.get() - acceptedBefore);
        assertEquals(1, function.attemptedReturns.size() - returnsBefore);
        assertEquals(0, decoy.entries.get());
        assertEquals(List.of(new Fixtures.Pair(0, "7")), function.observedArguments.getFirst());
        assertEquals(List.of(new Fixtures.Pair(0, "7")), function.acceptedArguments.getFirst());
        assertSame(function.received.getFirst(), passedSnapshot[0]);
        assertEquals("{\"paid\":7}", function.attemptedReturns.getFirst().value());
        assertEquals(before, Fixtures.pairs(caller));
    }

    /** PF-014-02 treats valid JSON false as a successful business decline. */
    @Test
    @DisplayName("PF-014-02 Separate business meaning")
    void pf014_02_businessDecline() {
        RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
        function.result = values -> {
            function.effect("declined:" + values.get(0));
            return "false";
        };
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
        Map<Integer, String> caller = Fixtures.inputs("0", "\"unknown\"");
        List<Fixtures.Pair> before = Fixtures.beforeImage(caller);
        assertEquals("false", invoker.invoke(Fixtures.FUNCTION, caller));
        assertSame(function, registry.resolve(Fixtures.FUNCTION));
        assertEquals(List.of(new Fixtures.Pair(0, "\"unknown\"")), function.observedArguments.getFirst());
        assertEquals("\"unknown\"", function.acceptedArguments.getFirst().getFirst().value());
        assertEquals(new RecordingFunction.Attempt("false"), function.attemptedReturns.getFirst());
        assertEquals(List.of("declined:\"unknown\""), function.processingEffects);
        assertEquals(1, function.entries.get());
        assertEquals(1, function.acceptedCalls.get());
        assertEquals(before, Fixtures.pairs(caller));
    }

    /** Records resolution and contract lookup while delegating all registry behavior to the real directory. */
    private static final class RecordingRegistry implements ProcessingFunctionRegistry {
        private final InMemoryProcessingFunctionRegistry delegate;
        private final List<String> events;

        private RecordingRegistry(InMemoryProcessingFunctionRegistry delegate, List<String> events) {
            this.delegate = delegate;
            this.events = events;
        }

        /** Delegates registration without adding discovery observations. */
        @Override
        public void register(ProcessingFunction function) {
            delegate.register(function);
        }

        /** Records Topic resolution before returning the delegated executable. */
        @Override
        public ProcessingFunction resolve(Topic functionName) {
            events.add("resolve:" + functionName.value());
            return delegate.resolve(functionName);
        }

        /** Records contract lookup before returning the retained definition. */
        @Override
        public ProcessingFunctionDefinition getDefinition(Topic functionName) {
            events.add("definition:" + functionName.value());
            return delegate.getDefinition(functionName);
        }

        /** Returns the real directory's immutable point-in-time name snapshot. */
        @Override
        public Set<Topic> getRegisteredFunctionNames() {
            return delegate.getRegisteredFunctionNames();
        }
    }
}
