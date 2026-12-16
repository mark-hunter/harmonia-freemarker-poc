package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-017 verifies invocation entry and side effects without rollback semantics. */
class Pf017ProcessingSideEffectsTest {

    /** PF-017-01 retains effect A after failure, prevents B and requires explicit retry. */
    @Test
    @DisplayName("PF-017-01 Retain effects after execution failure")
    void pf017_01_retainedEffectAfterFailure() {
        RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        var invoker = new DefaultProcessingFunctionInvoker(registry);
        IllegalStateException sentinel = new IllegalStateException("failure after effect A");
        function.result = values -> {
            function.effect("A");
            if (function.processingEffects.size() == 1) {
                throw sentinel;
            }
            function.effect("B");
            return "true";
        };
        var caller = Fixtures.defaultInput();
        var before = Fixtures.beforeImage(caller);
        var failure = assertThrows(FunctionExecutionException.class, () -> invoker.invoke(Fixtures.FUNCTION, caller));
        assertSame(sentinel, failure.getCause());
        Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", null, "7", sentinel.getMessage());
        assertEquals(List.of("A"), function.processingEffects);
        assertEquals(1, function.entries.get());
        assertEquals(1, function.acceptedCalls.get());
        assertEquals(before, function.acceptedArguments.getFirst());
        assertTrue(function.attemptedReturns.isEmpty());
        assertEquals(before, Fixtures.pairs(caller));

        Fixtures.assertSuccess(invoker, function, caller, List.of(new Fixtures.Pair(0, "7")), "true");
        assertEquals(List.of("A", "A", "B"), function.processingEffects);
    }

    /** PF-017-02 retains effects made before malformed-return validation and requires explicit invocation. */
    @Test
    @DisplayName("PF-017-02 Retain effect after return validation failure")
    void pf017_02_returnFailureRetainsEffect() {
        RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
        function.result = values -> {
            function.effect("A");
            return function.processingEffects.size() == 1 ? "{" : "true";
        };
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        var invoker = new DefaultProcessingFunctionInvoker(registry);
        Map<Integer, String> caller = Fixtures.defaultInput();
        List<Fixtures.Pair> before = Fixtures.beforeImage(caller);
        int entriesBefore = function.entries.get();
        int acceptedBefore = function.acceptedCalls.get();
        int returnsBefore = function.attemptedReturns.size();
        FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                () -> invoker.invoke(Fixtures.FUNCTION, caller));
        Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", null, "7", "{");
        assertTrue(Fixtures.hasCause(failure, jakarta.json.stream.JsonParsingException.class));
        assertEquals(before, function.acceptedArguments.getFirst());
        assertEquals(List.of("A"), function.processingEffects);
        assertEquals(1, function.entries.get() - entriesBefore);
        assertEquals(1, function.acceptedCalls.get() - acceptedBefore);
        assertEquals(1, function.attemptedReturns.size() - returnsBefore);
        assertEquals("{", function.attemptedReturns.getLast().value());
        assertEquals(before, Fixtures.pairs(caller));

        Fixtures.assertSuccess(invoker, function, caller, List.of(new Fixtures.Pair(0, "7")), "true");
        assertEquals(List.of("A", "A"), function.processingEffects);
    }
}
