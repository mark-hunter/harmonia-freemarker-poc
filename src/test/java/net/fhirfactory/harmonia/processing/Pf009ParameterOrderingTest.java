package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-009 verifies natural numerical ordering and ownership of invocation snapshots. */
class Pf009ParameterOrderingTest {

    /** PF-009-01 sorts keys naturally irrespective of caller map type or comparator. */
    @Test
    @DisplayName("PF-009-01 Sort parameter positions numerically")
    void pf009_01_sortNumerically() {
        Map<Integer, FunctionParameter> declared = new HashMap<>();
        for (int i = 0; i <= 10; i++) {
            declared.put(i, Fixtures.parameter("p" + i, SerialisationFormat.JSON, i == 0 || i == 2 || i == 10));
        }
        ProcessingFunctionDefinition definition = Fixtures.definition("pay/v1", declared, SerialisationFormat.JSON);
        RecordingFunction function = new RecordingFunction(definition);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
        List<Map<Integer, String>> callers = new ArrayList<>();
        callers.add(Fixtures.inputs("10", "100", "2", "20", "0", "0"));
        TreeMap<Integer, String> descending = new TreeMap<>(Collections.reverseOrder());
        descending.putAll(callers.get(0));
        callers.add(descending);
        callers.add(new HashMap<>(callers.get(0)));

        List<Fixtures.Pair> expected = List.of(new Fixtures.Pair(0, "0"),
                new Fixtures.Pair(2, "20"), new Fixtures.Pair(10, "100"));
        assertEquals(List.of(10, 2, 0), new ArrayList<>(callers.get(0).keySet()));
        assertEquals(List.of(10, 2, 0), new ArrayList<>(callers.get(1).keySet()));
        for (int i = 0; i < callers.size(); i++) {
            Map<Integer, String> caller = callers.get(i);
            List<Fixtures.Pair> before = Fixtures.beforeImage(caller);
            int entryBefore = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnsBefore = function.attemptedReturns.size();
            assertEquals("true", invoker.invoke(definition.functionName(), caller));
            assertSame(function, registry.resolve(definition.functionName()));
            assertEquals(1, function.entries.get() - entryBefore);
            assertEquals(1, function.acceptedCalls.get() - acceptedBefore);
            assertEquals(1, function.attemptedReturns.size() - returnsBefore);
            assertEquals(expected, function.observedArguments.get(i), "caller variant " + i);
            assertEquals(expected, function.acceptedArguments.get(i), "accepted variant " + i);
            assertEquals(before, Fixtures.pairs(caller), "caller map changed for variant " + i);
            assertEquals("true", function.attemptedReturns.get(i).value());
        }
        assertEquals(callers.size(), function.entries.get());
    }

    /** PF-009-02 proves the passed snapshot is immutable and detached from caller changes. */
    @Test
    @DisplayName("PF-009-02 Protect invocation snapshot")
    void pf009_02_protectSnapshot() {
        RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
        Map<Integer, String> caller = Fixtures.defaultInput();
        List<Fixtures.Pair> callerBefore = Fixtures.beforeImage(caller);
        List<Fixtures.Mutation> mutations = new ArrayList<>();
        function.inExecute = snapshot -> mutations.addAll(Fixtures.probe(snapshot, "8"));
        Fixtures.assertSuccess(invoker, function, caller, callerBefore, "true");
        Fixtures.assertImmutable(callerBefore, mutations);
        var captured = function.received.getFirst();
        assertEquals(List.of(new Fixtures.Pair(0, "7")), Fixtures.pairs(captured));
        caller.put(0, "8");
        assertEquals(List.of(new Fixtures.Pair(0, "8")), Fixtures.pairs(caller));
        assertEquals(List.of(new Fixtures.Pair(0, "7")), Fixtures.pairs(captured));
        caller.put(2, "9");
        assertEquals(List.of(new Fixtures.Pair(0, "8"), new Fixtures.Pair(2, "9")), Fixtures.pairs(caller));
        assertEquals(List.of(new Fixtures.Pair(0, "7")), Fixtures.pairs(captured));
        caller.clear();
        assertEquals(List.of(), Fixtures.pairs(caller));
        assertEquals(List.of(new Fixtures.Pair(0, "7")), Fixtures.pairs(captured));
        Fixtures.assertImmutable(callerBefore, Fixtures.probe(captured, "8"));
    }

    /** PF-009-03 validates and executes using the same snapshot after caller mutation. */
    @Test
    @DisplayName("PF-009-03 Trace snapshot ownership")
    void pf009_03_traceSnapshot() {
        ProcessingFunctionDefinition definition = Fixtures.definition("pay/v1", Map.of(
                0, Fixtures.parameter("zero", SerialisationFormat.JSON, true),
                10, Fixtures.parameter("ten", SerialisationFormat.JSON, true)), SerialisationFormat.JSON);
        RecordingFunction function = new RecordingFunction(definition);
        Map<Integer, String> caller = Fixtures.inputs("10", "9", "0", "7");
        List<Fixtures.Pair> callerBefore = Fixtures.beforeImage(caller);
        List<Fixtures.Pair> beforeEdits = new ArrayList<>();
        List<Fixtures.Mutation> mutations = new ArrayList<>();
        function.inExecute = values -> {
            beforeEdits.addAll(Fixtures.pairs(caller));
            caller.put(10, "5");
            caller.remove(0);
            mutations.addAll(Fixtures.probe(values, "8"));
        };
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
        assertEquals("true", invoker.invoke(definition.functionName(), caller));
        List<Fixtures.Pair> expected = List.of(new Fixtures.Pair(0, "7"), new Fixtures.Pair(10, "9"));
        assertEquals(expected, function.observedArguments.getFirst());
        assertEquals(expected, function.acceptedArguments.getFirst());
        assertEquals(1, function.entries.get());
        assertEquals(1, function.acceptedCalls.get());
        assertEquals(callerBefore, beforeEdits);
        Fixtures.assertImmutable(expected, mutations);
        assertEquals(expected, function.postHookArguments.getFirst());
        assertEquals(List.of(new Fixtures.Pair(10, "5")), Fixtures.pairs(caller));
        var retained = function.received.getFirst();
        assertEquals(expected, Fixtures.pairs(retained));
        Fixtures.assertImmutable(expected, Fixtures.probe(retained, "8"));

        Map<Integer, String> malformed = Fixtures.inputs("10", "[", "0", "7");
        List<Fixtures.Pair> malformedBefore = Fixtures.beforeImage(malformed);
        int entriesBefore = function.entries.get();
        int acceptedBefore = function.acceptedCalls.get();
        int returnsBefore = function.attemptedReturns.size();
        FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                () -> invoker.invoke(definition.functionName(), malformed));
        Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", 10, "[");
        assertTrue(Fixtures.hasCause(failure, jakarta.json.stream.JsonParsingException.class));
        assertSame(function, registry.resolve(definition.functionName()));
        assertEquals(0, function.entries.get() - entriesBefore);
        assertEquals(0, function.acceptedCalls.get() - acceptedBefore);
        assertEquals(0, function.attemptedReturns.size() - returnsBefore);
        assertEquals(malformedBefore, Fixtures.pairs(malformed));

        function.inExecute = ignored -> { };
        Map<Integer, String> corrected = Fixtures.inputs("10", "9", "0", "7");
        Fixtures.assertSuccess(invoker, function, corrected, expected, "true");
    }
}
