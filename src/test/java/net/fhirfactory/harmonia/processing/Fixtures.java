package net.fhirfactory.harmonia.processing;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Small metadata and invocation fixtures shared by the ProcessingFunction vectors. */
final class Fixtures {

    static final Topic FUNCTION = new Topic("pay/v1");
    static final FunctionParameter PARAMETER = parameter("amount", SerialisationFormat.JSON, true);
    static final FunctionReturn RETURN = new FunctionReturn(
            new Topic("decision"), new Topic("DecisionShape"), SerialisationFormat.JSON);
    static final ProcessingFunctionDefinition DEFINITION = new ProcessingFunctionDefinition(
            FUNCTION, "Pay invoice", new LinkedHashMap<>(Map.of(0, PARAMETER)), RETURN);

    /** One independently copied key/value pair, including nulls used by invalid-input tests. */
    record Pair(Integer position, Object value) {
    }

    private Fixtures() {
    }

    /** Builds a parameter contract with shared concept and structure topics. */
    static FunctionParameter parameter(String name, SerialisationFormat format, boolean mandatory) {
        return new FunctionParameter(name, new Topic("Money"), new Topic("AmountShape"), format, mandatory);
    }

    /** Builds a mutable insertion-ordered invocation map from alternating numeric-key and value strings. */
    static LinkedHashMap<Integer, String> inputs(String... keyValues) {
        LinkedHashMap<Integer, String> values = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            values.put(Integer.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        return values;
    }

    /** Returns the accepted mutable insertion-ordered default request, {@code 0 -> 7}. */
    static LinkedHashMap<Integer, String> defaultInput() {
        return inputs("0", "7");
    }

    /** Copies map entries in their actual encounter order without sorting or repairing them. */
    static List<Pair> pairs(Map<Integer, ?> values) {
        List<Pair> copy = new ArrayList<>();
        for (Map.Entry<Integer, ?> entry : values.entrySet()) {
            copy.add(new Pair(entry.getKey(), entry.getValue()));
        }
        return List.copyOf(copy);
    }

    /** Captures a caller-map before-image in encounter order, preserving null-capable values. */
    static List<Pair> beforeImage(Map<Integer, ?> values) {
        return pairs(values);
    }

    /** Registration of a fresh recorder must leave its first entry available for the request. */
    static void register(ProcessingFunctionRegistry registry, RecordingFunction function) {
        registry.register(function);
        assertEquals(0, function.entries.get(), "execution during registration");
    }

    /** Checks a single successful request against independent expected pairs and caller traversal. */
    static void assertSuccess(ProcessingFunctionInvoker invoker, RecordingFunction function,
                              Map<Integer, String> caller, List<Pair> expected, String result) {
        var before = beforeImage(caller);
        int entries = function.entries.get();
        int accepted = function.acceptedCalls.get();
        int attempts = function.attemptedReturns.size();
        assertEquals(result, invoker.invoke(function.definition.functionName(), caller), before.toString());
        assertEquals(before, pairs(caller));
        assertEquals(entries + 1, function.entries.get());
        assertEquals(accepted + 1, function.acceptedCalls.get());
        assertEquals(expected, function.observedArguments.getLast());
        assertEquals(expected, function.acceptedArguments.getLast());
        assertEquals(attempts + 1, function.attemptedReturns.size());
        assertEquals(new RecordingFunction.Attempt(result), function.attemptedReturns.getLast());
    }

    /** Preserves both control and target observations for assertions outside execute. */
    record Mutation(String operation, List<Pair> control, RuntimeException failure, List<Pair> after) {
    }

    /** Tries each change on a fresh mutable copy before attempting it on the populated target. */
    static <T> List<Mutation> probe(Map<Integer, T> target, T replacement) {
        var first = target.keySet().iterator().next();
        return List.of(
                attempt(target, "insert", map -> map.put(Integer.MAX_VALUE, replacement)),
                attempt(target, "remove", map -> map.remove(first)),
                attempt(target, "replace", map -> map.entrySet().iterator().next().setValue(replacement)),
                attempt(target, "iterator", map -> {
                    var iterator = map.entrySet().iterator();
                    iterator.next();
                    iterator.remove();
                }));
    }

    /** Records a normal return as a missing rejection, keeping the actual exception otherwise. */
    private static <T> Mutation attempt(Map<Integer, T> target, String operation, Consumer<Map<Integer, T>> edit) {
        var control = new LinkedHashMap<>(target);
        edit.accept(control);
        var changed = pairs(control);
        RuntimeException failure = null;
        try {
            edit.accept(target);
        } catch (RuntimeException rejected) {
            failure = rejected;
        }
        return new Mutation(operation, changed, failure, pairs(target));
    }

    /** Requires each calibrated change to fail with the specified exception and preserve order. */
    static void assertImmutable(List<Pair> expected, List<Mutation> observations) {
        assertEquals(4, observations.size());
        for (Mutation mutation : observations) {
            assertNotEquals(expected, mutation.control(), mutation.operation());
            assertTrue(mutation.failure() instanceof UnsupportedOperationException, mutation::toString);
            assertEquals(expected, mutation.after(), mutation.operation());
        }
    }

    /** Finds the public parser type without relying on implementation-specific messages. */
    static boolean hasCause(Throwable failure, Class<? extends Throwable> type) {
        for (Throwable cause = failure.getCause(); cause != null; cause = cause.getCause()) {
            if (type.isInstance(cause)) {
                return true;
            }
        }
        return false;
    }

    /** Checks that a framework message carries the Topic and position but excludes private markers. */
    static void assertDiagnostic(String message, String topic, Integer position, String... privateMarkers) {
        assertTrue(message.contains(topic), "diagnostic missing Topic " + topic + ": " + message);
        if (position != null) {
            assertTrue(message.contains("position " + position), "diagnostic missing position " + position + ": " + message);
        }
        for (String marker : privateMarkers) {
            if (marker != null && !marker.isEmpty()) {
                assertTrue(!message.contains(marker), "diagnostic leaked payload marker: " + message);
            }
        }
    }

    /** Calibrates the recorder's rejection gate independently of framework invocation. */
    static void calibrateRejection() {
        RecordingFunction calibration = new RecordingFunction(DEFINITION);
        calibration.acceptance = ignored -> false;
        int entriesBefore = calibration.entries.get();
        int acceptedBefore = calibration.acceptedCalls.get();
        var caller = defaultInput();
        var before = beforeImage(caller);
        assertThrows(IllegalArgumentException.class, () -> calibration.execute(caller));
        assertEquals(before, pairs(caller));
        assertEquals(1, calibration.entries.get() - entriesBefore);
        assertEquals(0, calibration.acceptedCalls.get() - acceptedBefore);
    }

    /** Builds the accepted default metadata while changing only the Topic, parameter map and return format. */
    static ProcessingFunctionDefinition definition(String name, Map<Integer, FunctionParameter> parameters,
                                                   SerialisationFormat returnFormat) {
        return defaultDefinition(name, parameters, returnFormat);
    }

    /** Builds a default-metadata definition with only its requested return format changed. */
    static ProcessingFunctionDefinition defaultDefinition(String name,
                                                           Map<Integer, FunctionParameter> parameters,
                                                           SerialisationFormat returnFormat) {
        return new ProcessingFunctionDefinition(new Topic(name), "Pay invoice", parameters,
                new FunctionReturn(new Topic("decision"), new Topic("DecisionShape"), returnFormat));
    }

}
