package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-016 verifies phase classification, exception identity, cause and diagnostic boundaries. */
class Pf016FailurePropagationTest {

    /** PF-016-01 classifies unresolved functions and pre-execution validation separately. */
    @Test
    @DisplayName("PF-016-01 Keep resolution and validation phases")
    void pf016_01_preExecutionPhases() {
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
        Fixtures.register(registry, function);
        var invoker = new DefaultProcessingFunctionInvoker(registry);
        Map<Integer, String> malformedInput = Fixtures.inputs("0", "[");
        List<Fixtures.Pair> malformedBefore = Fixtures.beforeImage(malformedInput);
        Topic unknown = new Topic("pay/v9");
        FunctionResolutionException unresolved = assertThrows(FunctionResolutionException.class,
                () -> invoker.invoke(unknown, malformedInput));
        Fixtures.assertDiagnostic(unresolved.getMessage(), "pay/v9", null, "[");
        assertEquals(0, function.entries.get());
        assertEquals(malformedBefore, Fixtures.pairs(malformedInput));
        var beforeValidation = Fixtures.beforeImage(malformedInput);
        FunctionValidationException malformed = assertThrows(FunctionValidationException.class,
                () -> invoker.invoke(Fixtures.FUNCTION, malformedInput));
        Fixtures.assertDiagnostic(malformed.getMessage(), "pay/v1", 0, "[");
        assertSame(function, registry.resolve(Fixtures.FUNCTION));
        assertEquals(0, function.entries.get());
        assertEquals(0, function.acceptedCalls.get());
        assertEquals(0, function.attemptedReturns.size());
        assertTrue(Fixtures.hasCause(malformed, jakarta.json.stream.JsonParsingException.class));
        assertEquals(beforeValidation, Fixtures.pairs(malformedInput));
        malformedInput.put(0, "7");
        Fixtures.assertSuccess(invoker, function, malformedInput, List.of(new Fixtures.Pair(0, "7")), "true");
    }

    /** PF-016-02 preserves JSON and XML parser causes on both input and return validation paths. */
    @Test
    @DisplayName("PF-016-02 Preserve input and return parser causes")
    void pf016_02_preserveParserCauses() {
        for (SerialisationFormat format : SerialisationFormat.values()) {
            ProcessingFunctionDefinition definition = Fixtures.defaultDefinition("pay/v1", Map.of(0,
                    Fixtures.parameter("amount", format, true)), format);
            RecordingFunction function = new RecordingFunction(definition);
            String malformedInput = format == SerialisationFormat.JSON ? "[1,]" : "<a></b>";
            String validInput = format == SerialisationFormat.JSON ? "true" : "<r/>";
            String validResult = format == SerialisationFormat.JSON ? "true" : "<ok/>";
            function.result = ignored -> validResult;
            InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
            Fixtures.register(registry, function);
            DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);

            int entriesBefore = function.entries.get();
            var invalid = Fixtures.inputs("0", malformedInput);
            var invalidBefore = Fixtures.beforeImage(invalid);
            FunctionValidationException inputFailure = assertThrows(FunctionValidationException.class,
                    () -> invoker.invoke(Fixtures.FUNCTION, invalid),
                    format + " input parse failure");
            Fixtures.assertDiagnostic(inputFailure.getMessage(), "pay/v1", 0, malformedInput);
            assertTrue(Fixtures.hasCause(inputFailure, parserType(format)), format + " input parser cause");
            assertSame(function, registry.resolve(Fixtures.FUNCTION));
            assertEquals(0, function.entries.get() - entriesBefore, format + " input phase");
            assertEquals(0, function.acceptedCalls.get());
            assertEquals(0, function.attemptedReturns.size());
            assertEquals(invalidBefore, Fixtures.pairs(invalid));
            var caller = Fixtures.inputs("0", validInput);
            var expected = List.of(new Fixtures.Pair(0, validInput));
            Fixtures.assertSuccess(invoker, function, caller, expected, validResult);

            String malformedReturn = format == SerialisationFormat.JSON ? "[1,]" : "<a></b>";
            function.result = ignored -> malformedReturn;
            int entriesBeforeReturn = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnsBefore = function.attemptedReturns.size();
            var before = Fixtures.beforeImage(caller);
            FunctionValidationException returnFailure = assertThrows(FunctionValidationException.class,
                    () -> invoker.invoke(Fixtures.FUNCTION, caller),
                    format + " return parse failure");
            Fixtures.assertDiagnostic(returnFailure.getMessage(), "pay/v1", null, malformedReturn);
            assertTrue(Fixtures.hasCause(returnFailure, parserType(format)), format + " return parser cause");
            assertEquals(1, function.entries.get() - entriesBeforeReturn);
            assertEquals(1, function.acceptedCalls.get() - acceptedBefore);
            assertEquals(1, function.attemptedReturns.size() - returnsBefore);
            assertEquals(malformedReturn, function.attemptedReturns.getLast().value());

            function.result = ignored -> validResult;
            assertEquals(before, Fixtures.pairs(caller));
            assertEquals(expected, function.observedArguments.getLast());
            Fixtures.assertSuccess(invoker, function, caller, expected, validResult);
        }
    }

    /** PF-016-03 wraps every non-execution runtime failure and preserves an existing execution failure. */
    @Test
    @DisplayName("PF-016-03 Preserve execution exception")
    void pf016_03_preserveExecutionException() {
        for (RuntimeException injected : new RuntimeException[]{
                new IllegalStateException("private runtime cause"),
                new FunctionExecutionException("Function 'pay/v1' supplied execution failure"),
                new FunctionResolutionException("nested resolution marker"),
                new FunctionValidationException("nested validation marker")}) {
            RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
            function.runtimeFailure = injected;
            InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
            Fixtures.register(registry, function);
            DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
            int entriesBefore = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnsBefore = function.attemptedReturns.size();
            var caller = Fixtures.defaultInput();
            var before = Fixtures.beforeImage(caller);
            FunctionExecutionException actual = assertThrows(FunctionExecutionException.class,
                    () -> invoker.invoke(Fixtures.FUNCTION, caller), injected.getClass().getSimpleName());
            if (injected instanceof FunctionExecutionException) {
                assertSame(injected, actual);
                assertNull(actual.getCause());
                assertTrue(actual.getMessage().contains("pay/v1"));
            } else {
                assertSame(injected, actual.getCause());
                Fixtures.assertDiagnostic(actual.getMessage(), "pay/v1", null, "7", injected.getMessage());
            }
            assertSame(function, registry.resolve(Fixtures.FUNCTION));
            assertEquals(1, function.entries.get() - entriesBefore);
            assertEquals(1, function.acceptedCalls.get() - acceptedBefore);
            assertEquals(0, function.attemptedReturns.size() - returnsBefore);
            assertEquals(before, Fixtures.pairs(caller));
            assertEquals(before, function.acceptedArguments.getLast());
            function.runtimeFailure = null;
            Fixtures.assertSuccess(invoker, function, caller, List.of(new Fixtures.Pair(0, "7")), "true");
        }
    }

    /** PF-016-04 preserves the four exception classes' hierarchy and sentinel causes. */
    @Test
    @DisplayName("PF-016-04 Verify exception hierarchy and causes")
    void pf016_04_exceptionHierarchy() {
        IllegalArgumentException baseCause = new IllegalArgumentException("base sentinel");
        IllegalArgumentException resolutionCause = new IllegalArgumentException("resolution sentinel");
        IllegalArgumentException validationCause = new IllegalArgumentException("validation sentinel");
        IllegalArgumentException executionCause = new IllegalArgumentException("execution sentinel");
        List<ProcessingFunctionException> failures = List.of(
                new ProcessingFunctionException("base", baseCause),
                new FunctionResolutionException("resolution", resolutionCause),
                new FunctionValidationException("validation", validationCause),
                new FunctionExecutionException("execution", executionCause));
        List<Throwable> causes = List.of(baseCause, resolutionCause, validationCause, executionCause);
        List<Class<?>> directSuperclasses = List.of(RuntimeException.class,
                ProcessingFunctionException.class, ProcessingFunctionException.class, ProcessingFunctionException.class);
        for (int i = 0; i < failures.size(); i++) {
            ProcessingFunctionException failure = failures.get(i);
            assertEquals(directSuperclasses.get(i), failure.getClass().getSuperclass(), failure.getClass().getName());
            assertSame(causes.get(i), failure.getCause(), failure.getClass().getName());
        }
    }

    /** PF-016-05 propagates Error unchanged with observations and a subsequent successful control. */
    @Test
    @DisplayName("PF-016-05 Propagate Error unchanged")
    void pf016_05_errorPropagation() {
        RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
        AssertionError expected = new AssertionError("fatal marker");
        function.error = expected;
        int entriesBefore = function.entries.get();
        int acceptedBefore = function.acceptedCalls.get();
        int returnsBefore = function.attemptedReturns.size();
        var caller = Fixtures.defaultInput();
        var before = Fixtures.beforeImage(caller);
        AssertionError actual = assertThrows(AssertionError.class,
                () -> invoker.invoke(Fixtures.FUNCTION, caller));
        assertSame(expected, actual);
        assertEquals(1, function.entries.get() - entriesBefore);
        assertEquals(1, function.acceptedCalls.get() - acceptedBefore);
        assertEquals(0, function.attemptedReturns.size() - returnsBefore);
        assertEquals(before, Fixtures.pairs(caller));
        assertEquals(before, function.acceptedArguments.getLast());
        function.error = null;
        Fixtures.assertSuccess(invoker, function, caller, List.of(new Fixtures.Pair(0, "7")), "true");
    }

    /** PF-016-06 reports parameter location without disclosing input or parser messages. */
    @Test
    @DisplayName("PF-016-06 Protect payload diagnostics")
    void pf016_06_protectDiagnostics() {
        ProcessingFunctionDefinition definition = Fixtures.defaultDefinition("pay/v1", Map.of(12,
                Fixtures.PARAMETER), SerialisationFormat.JSON);
        RecordingFunction function = new RecordingFunction(definition);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);

        String argumentMarker = "ARG_PRIVATE_81";
        String outputMarker = "OUT_PRIVATE_92";
        String valid = "\"ARG_PRIVATE_81\"";
        var expected = List.of(new Fixtures.Pair(12, valid));
        var caller = Fixtures.inputs("12", valid);
        var unknown = new Topic("pay/v9");
        var before = Fixtures.beforeImage(caller);
        assertEquals(expected, before);
        var unresolved = assertThrows(FunctionResolutionException.class, () -> invoker.invoke(unknown, caller));
        Fixtures.assertDiagnostic(unresolved.getMessage(), "pay/v9", null, argumentMarker, outputMarker);
        assertEquals(before, Fixtures.pairs(caller));
        assertEquals(0, function.entries.get());
        Fixtures.assertSuccess(invoker, function, caller, expected, "true");

        var malformed = Fixtures.inputs("12", "[\"ARG_PRIVATE_81\",]");
        assertTrue(malformed.get(12).contains(argumentMarker));
        for (var invalid : List.of(new LinkedHashMap<Integer, String>(), malformed)) {
            var image = Fixtures.beforeImage(invalid);
            int entries = function.entries.get();
            int accepted = function.acceptedCalls.get();
            int attempts = function.attemptedReturns.size();
            var failure = assertThrows(FunctionValidationException.class,
                    () -> invoker.invoke(Fixtures.FUNCTION, invalid), image.toString());
            Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", 12, argumentMarker, outputMarker,
                    "Invalid JSON text");
            assertEquals(image, Fixtures.pairs(invalid));
            if (invalid == malformed) {
                assertTrue(Fixtures.hasCause(failure, jakarta.json.stream.JsonParsingException.class));
            }
            assertSame(function, registry.resolve(Fixtures.FUNCTION));
            assertEquals(entries, function.entries.get());
            assertEquals(accepted, function.acceptedCalls.get());
            assertEquals(attempts, function.attemptedReturns.size());
            Fixtures.assertSuccess(invoker, function, caller, expected, "true");
        }

        String privateMessage = "failure contains ARG_PRIVATE_81";
        var injected = new IllegalStateException(privateMessage);
        function.runtimeFailure = injected;
        int priorEntries = function.entries.get();
        int priorAccepted = function.acceptedCalls.get();
        int priorAttempts = function.attemptedReturns.size();
        before = Fixtures.beforeImage(caller);
        var execution = assertThrows(FunctionExecutionException.class, () -> invoker.invoke(Fixtures.FUNCTION, caller));
        Fixtures.assertDiagnostic(execution.getMessage(), "pay/v1", null, argumentMarker, outputMarker);
        assertSame(injected, execution.getCause());
        assertEquals(privateMessage, execution.getCause().getMessage());
        assertEquals(before, Fixtures.pairs(caller));
        assertEquals(priorEntries + 1, function.entries.get());
        assertEquals(priorAccepted + 1, function.acceptedCalls.get());
        assertEquals(expected, function.acceptedArguments.getLast());
        assertEquals(priorAttempts, function.attemptedReturns.size());
        function.runtimeFailure = null;
        Fixtures.assertSuccess(invoker, function, caller, expected, "true");

        function.result = ignored -> "[\"OUT_PRIVATE_92\",]";
        before = Fixtures.beforeImage(caller);
        priorEntries = function.entries.get();
        priorAccepted = function.acceptedCalls.get();
        priorAttempts = function.attemptedReturns.size();
        var post = assertThrows(FunctionValidationException.class, () -> invoker.invoke(Fixtures.FUNCTION, caller));
        Fixtures.assertDiagnostic(post.getMessage(), "pay/v1", null, argumentMarker, outputMarker, "Invalid JSON text");
        assertTrue(Fixtures.hasCause(post, jakarta.json.stream.JsonParsingException.class));
        assertEquals(before, Fixtures.pairs(caller));
        assertEquals(priorEntries + 1, function.entries.get());
        assertEquals(priorAccepted + 1, function.acceptedCalls.get());
        assertEquals(expected, function.acceptedArguments.getLast());
        assertEquals(priorAttempts + 1, function.attemptedReturns.size());
        assertEquals("[\"" + outputMarker + "\",]", function.attemptedReturns.getLast().value());
        function.result = ignored -> "true";
        Fixtures.assertSuccess(invoker, function, caller, expected, "true");

        for (String marker : List.of(argumentMarker, outputMarker)) {
            String contaminated = "pay/v1 position 12 " + marker;
            assertThrows(AssertionError.class,
                    () -> Fixtures.assertDiagnostic(contaminated, "pay/v1", 12, argumentMarker, outputMarker), marker);
        }
    }

    /** Selects the public parser exception expected for the declared syntax format. */
    private static Class<? extends Throwable> parserType(SerialisationFormat format) {
        return format == SerialisationFormat.JSON
                ? jakarta.json.stream.JsonParsingException.class : org.xml.sax.SAXParseException.class;
    }
}
