package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-010 verifies required, optional, unknown, null and empty invocation arguments. */
class Pf010ParameterValidationTest {

    /** Declares a single optional gap between two mandatory JSON positions. */
    private ProcessingFunctionDefinition threeParameters() {
        return Fixtures.definition("pay/v1", Map.of(0, Fixtures.parameter("a", SerialisationFormat.JSON, true),
                1, Fixtures.parameter("b", SerialisationFormat.JSON, false),
                2, Fixtures.parameter("c", SerialisationFormat.JSON, true)), SerialisationFormat.JSON);
    }

    /** PF-010-01 preserves an omitted optional position without a placeholder. */
    @Test
    @DisplayName("PF-010-01 Keep optional gap")
    void pf010_01_optionalGap() {
        ProcessingFunctionDefinition definition = threeParameters();
        RecordingFunction function = new RecordingFunction(definition);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        var invoker = new DefaultProcessingFunctionInvoker(registry);
        List<Map<Integer, String>> callers = List.of(Fixtures.inputs("0", "7", "1", "8", "2", "9"),
                Fixtures.inputs("0", "7", "2", "9"));
        List<List<Fixtures.Pair>> expected = List.of(
                List.of(new Fixtures.Pair(0, "7"), new Fixtures.Pair(1, "8"), new Fixtures.Pair(2, "9")),
                List.of(new Fixtures.Pair(0, "7"), new Fixtures.Pair(2, "9")));
        for (int i = 0; i < callers.size(); i++) {
            Map<Integer, String> caller = callers.get(i);
            List<Fixtures.Pair> before = Fixtures.beforeImage(caller);
            int entryBefore = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnBefore = function.attemptedReturns.size();
            assertEquals("true", invoker.invoke(definition.functionName(), caller));
            assertSame(function, registry.resolve(definition.functionName()));
            assertEquals(1, function.entries.get() - entryBefore);
            assertEquals(1, function.acceptedCalls.get() - acceptedBefore);
            assertEquals(1, function.attemptedReturns.size() - returnBefore);
            assertEquals(expected.get(i), function.observedArguments.get(i));
            assertEquals(expected.get(i), function.acceptedArguments.get(i));
            assertEquals(before, Fixtures.pairs(caller));
        }
    }

    /** PF-010-02 rejects either missing mandatory parameter before entry. */
    @Test
    @DisplayName("PF-010-02 Require mandatory values")
    void pf010_02_mandatoryValues() {
        ProcessingFunctionDefinition definition = threeParameters();
        RecordingFunction function = new RecordingFunction(definition);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        var invoker = new DefaultProcessingFunctionInvoker(registry);
        for (int missing : new int[]{0, 2}) {
            Map<Integer, String> input = Fixtures.inputs("0", "7", "1", "8", "2", "9");
            input.remove(missing);
            List<Fixtures.Pair> before = Fixtures.beforeImage(input);
            int entriesBefore = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnsBefore = function.attemptedReturns.size();
            FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                    () -> invoker.invoke(definition.functionName(), input), "missing position " + missing);
            Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", missing, "7", "8", "9");
            assertSame(function, registry.resolve(definition.functionName()));
            assertEquals(0, function.entries.get() - entriesBefore);
            assertEquals(0, function.acceptedCalls.get() - acceptedBefore);
            assertEquals(0, function.attemptedReturns.size() - returnsBefore);
            assertEquals(before, Fixtures.pairs(input));

            input.put(missing, missing == 0 ? "7" : "9");
            List<Fixtures.Pair> correctedBefore = Fixtures.beforeImage(input);
            assertEquals("true", invoker.invoke(definition.functionName(), input));
            assertEquals(List.of(new Fixtures.Pair(0, "7"), new Fixtures.Pair(1, "8"),
                    new Fixtures.Pair(2, "9")), function.observedArguments.getLast());
            assertEquals(correctedBefore, Fixtures.pairs(input));
            assertEquals(1, function.entries.get() - entriesBefore);
            assertEquals(1, function.acceptedCalls.get() - acceptedBefore);
            assertEquals(1, function.attemptedReturns.size() - returnsBefore);
        }
    }

    /** PF-010-03 rejects undeclared, negative and null keys. */
    @Test
    @DisplayName("PF-010-03 Reject foreign parameter positions")
    void pf010_03_unknownPositions() {
        ProcessingFunctionDefinition definition = threeParameters();
        RecordingFunction function = new RecordingFunction(definition);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        var invoker = new DefaultProcessingFunctionInvoker(registry);
        for (Map<Integer, String> input : ListSupport.invalidPositions()) {
            Integer invalidPosition = invalidPosition(input);
            assertTrue(input.containsKey(invalidPosition));
            assertEquals("7", input.get(invalidPosition));
            List<Fixtures.Pair> before = Fixtures.beforeImage(input);
            int entriesBefore = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnsBefore = function.attemptedReturns.size();
            FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                    () -> invoker.invoke(definition.functionName(), input), "invalid position " + invalidPosition);
            Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", invalidPosition, "7");
            assertSame(function, registry.resolve(Fixtures.FUNCTION));
            assertEquals(0, function.entries.get() - entriesBefore);
            assertEquals(0, function.acceptedCalls.get() - acceptedBefore);
            assertEquals(0, function.attemptedReturns.size() - returnsBefore);
            assertEquals(before, Fixtures.pairs(input));
            input.remove(invalidPosition);
            Fixtures.assertSuccess(invoker, function, input, List.of(new Fixtures.Pair(0, "7"),
                    new Fixtures.Pair(1, "8"), new Fixtures.Pair(2, "9")), "true");
        }
    }

    /** PF-010-04 distinguishes Java null from the valid JSON text null. */
    @Test
    @DisplayName("PF-010-04 Reject Java null values")
    void pf010_04_nullValues() {
        ProcessingFunctionDefinition definition = threeParameters();
        RecordingFunction function = new RecordingFunction(definition);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        var invoker = new DefaultProcessingFunctionInvoker(registry);
        Map<Integer, String> requiredNull = new LinkedHashMap<>(Fixtures.inputs("0", "7", "1", "8", "2", "9"));
        requiredNull.put(0, null);
        Map<Integer, String> optionalNull = Fixtures.inputs("0", "7", "1", "8", "2", "9");
        optionalNull.put(1, null);
        for (Map<Integer, String> input : List.of(requiredNull, optionalNull)) {
            int nullPosition = input.get(0) == null ? 0 : 1;
            assertTrue(input.containsKey(nullPosition));
            assertNull(input.get(nullPosition));
            List<Fixtures.Pair> before = Fixtures.beforeImage(input);
            int entriesBefore = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnsBefore = function.attemptedReturns.size();
            FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                    () -> invoker.invoke(definition.functionName(), input));
            Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", nullPosition, "7", "8", "9");
            assertSame(function, registry.resolve(Fixtures.FUNCTION));
            assertEquals(0, function.entries.get() - entriesBefore);
            assertEquals(0, function.acceptedCalls.get() - acceptedBefore);
            assertEquals(0, function.attemptedReturns.size() - returnsBefore);
            assertEquals(before, Fixtures.pairs(input));
            input.put(nullPosition, "null");
            Fixtures.assertSuccess(invoker, function, input, List.of(
                    new Fixtures.Pair(0, nullPosition == 0 ? "null" : "7"),
                    new Fixtures.Pair(1, nullPosition == 1 ? "null" : "8"),
                    new Fixtures.Pair(2, "9")), "true");
        }
    }

    /** PF-010-05 accepts explicit empty maps only for zero-parameter or all-optional definitions. */
    @Test
    @DisplayName("PF-010-05 Distinguish empty and absent maps")
    void pf010_05_emptyAndAbsent() {
        for (ProcessingFunctionDefinition definition : List.of(
                Fixtures.defaultDefinition("pay/v1", Map.of(), SerialisationFormat.JSON),
                Fixtures.defaultDefinition("pay/v1", Map.of(0,
                        Fixtures.parameter("amount", SerialisationFormat.JSON, false)), SerialisationFormat.JSON))) {
            RecordingFunction function = new RecordingFunction(definition);
            InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
            Fixtures.register(registry, function);
            var invoker = new DefaultProcessingFunctionInvoker(registry);
            Map<Integer, String> empty = new LinkedHashMap<>();
            Fixtures.assertSuccess(invoker, function, empty, List.of(), "true");
            FunctionValidationException absent = assertThrows(FunctionValidationException.class,
                    () -> invoker.invoke(definition.functionName(), null));
            Fixtures.assertDiagnostic(absent.getMessage(), definition.functionName().value(), null);
            assertSame(function, registry.resolve(Fixtures.FUNCTION));
            assertEquals(1, function.entries.get());
            assertEquals(1, function.acceptedCalls.get());
            assertEquals(1, function.attemptedReturns.size());
            Fixtures.assertSuccess(invoker, function, empty, List.of(), "true");
        }
        ProcessingFunctionDefinition mandatory = Fixtures.defaultDefinition("pay/v1",
                Map.of(0, Fixtures.PARAMETER), SerialisationFormat.JSON);
        RecordingFunction function = new RecordingFunction(mandatory);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        var invoker = new DefaultProcessingFunctionInvoker(registry);
        Map<Integer, String> empty = new LinkedHashMap<>();
        List<Fixtures.Pair> emptyBefore = Fixtures.beforeImage(empty);
        int entriesBefore = function.entries.get();
        int acceptedBefore = function.acceptedCalls.get();
        int returnsBefore = function.attemptedReturns.size();
        FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                () -> invoker.invoke(mandatory.functionName(), empty));
        Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", 0);
        assertSame(function, registry.resolve(mandatory.functionName()));
        assertEquals(0, function.entries.get() - entriesBefore);
        assertEquals(0, function.acceptedCalls.get() - acceptedBefore);
        assertEquals(0, function.attemptedReturns.size() - returnsBefore);
        assertEquals(emptyBefore, Fixtures.pairs(empty));
        Fixtures.assertSuccess(invoker, function, Fixtures.defaultInput(), List.of(new Fixtures.Pair(0, "7")), "true");
    }

    /** Creates individually mutable invalid-position requests for the vector's isolated trials. */
    private static final class ListSupport {
        /** Returns populated maps with an undeclared, negative or Java-null position, each mapped to JSON 7. */
        static java.util.List<Map<Integer, String>> invalidPositions() {
            Map<Integer, String> extra = new LinkedHashMap<>(Fixtures.inputs("0", "7", "1", "8", "2", "9"));
            extra.put(3, "7");
            Map<Integer, String> negative = new LinkedHashMap<>(Fixtures.inputs("0", "7", "1", "8", "2", "9"));
            negative.put(-1, "7");
            Map<Integer, String> nullKey = new LinkedHashMap<>(Fixtures.inputs("0", "7", "1", "8", "2", "9"));
            nullKey.put(null, "7");
            return java.util.List.of(extra, negative, nullKey);
        }
    }

    /** Finds the single intentionally invalid position without losing a null key through Optional. */
    private static Integer invalidPosition(Map<Integer, String> input) {
        for (Integer position : input.keySet()) {
            if (position == null || position < 0 || position > 2) {
                return position;
            }
        }
        throw new AssertionError("Invalid-position fixture had no invalid key");
    }
}
