package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-011 checks complete JSON representations across all root value categories. */
class Pf011JsonRepresentationTest {

    /** Supplies a fresh default recorder for each JSON experiment. */
    private RecordingFunction function() {
        return new RecordingFunction(Fixtures.DEFINITION);
    }

    /** PF-011-01 accepts object, array, string, number, booleans and null roots unchanged. */
    @Test
    @DisplayName("PF-011-01 Accept JSON root categories")
    void pf011_01_rootCategories() {
        RecordingFunction function = function();
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        var invoker = new DefaultProcessingFunctionInvoker(registry);
        for (String value : new String[]{"{\"a\":[1,null]}", "[]", "\"Zoë\"", "-1.20e+3", "true", "false", "null"}) {
            Map<Integer, String> caller = Fixtures.inputs("0", value);
            List<Fixtures.Pair> before = Fixtures.beforeImage(caller);
            int entryBefore = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnBefore = function.attemptedReturns.size();
            assertEquals("true", invoker.invoke(Fixtures.FUNCTION, caller), "root variant " + value);
            assertSame(function, registry.resolve(Fixtures.FUNCTION));
            assertEquals(1, function.entries.get() - entryBefore, value);
            assertEquals(1, function.acceptedCalls.get() - acceptedBefore, value);
            assertEquals(1, function.attemptedReturns.size() - returnBefore, value);
            assertEquals(List.of(new Fixtures.Pair(0, value)), function.observedArguments.getLast(), value);
            assertEquals(value, function.acceptedArguments.getLast().getFirst().value(), value);
            assertEquals(before, Fixtures.pairs(caller), value);
            assertEquals("true", function.attemptedReturns.getLast().value(), value);
        }
    }

    /** PF-011-02 rejects empty, malformed and non-standard JSON values. */
    @Test
    @DisplayName("PF-011-02 Reject malformed JSON")
    void pf011_02_malformedJson() {
        RecordingFunction function = function();
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        var invoker = new DefaultProcessingFunctionInvoker(registry);
        for (String value : new String[]{"", "   ", "{", "[1,]", "\"open", "01", "NaN", "tru"}) {
            Map<Integer, String> caller = Fixtures.inputs("0", value);
            List<Fixtures.Pair> before = Fixtures.beforeImage(caller);
            int entryBefore = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnBefore = function.attemptedReturns.size();
            FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                    () -> invoker.invoke(Fixtures.FUNCTION, caller), "invalid JSON variant " + value);
            Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", 0, value);
            assertSame(function, registry.resolve(Fixtures.FUNCTION));
            assertEquals(0, function.entries.get() - entryBefore, value);
            assertEquals(0, function.acceptedCalls.get() - acceptedBefore, value);
            assertEquals(0, function.attemptedReturns.size() - returnBefore, value);
            assertEquals(before, Fixtures.pairs(caller), value);
            assertTrue(Fixtures.hasCause(failure, jakarta.json.stream.JsonParsingException.class), value);

            Map<Integer, String> corrected = Fixtures.inputs("0", "true");
            Fixtures.assertSuccess(invoker, function, corrected, List.of(new Fixtures.Pair(0, "true")), "true");
        }
    }

    /** PF-011-03 rejects trailing tokens but allows JSON whitespace after one root. */
    @Test
    @DisplayName("PF-011-03 Require complete JSON exhaustion")
    void pf011_03_exhaustJson() {
        RecordingFunction function = function();
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        var invoker = new DefaultProcessingFunctionInvoker(registry);
        String[] invalid = {"{} []", "true false", "null!", "\"a\"0", "7x", "[] /*x*/"};
        String[] prefixes = {"{}", "true", "null", "\"a\"", "7", "[]"};
        String[] whitespaceCharacters = {" ", "\t", "\r", "\n"};
        for (int i = 0; i < invalid.length; i++) {
            Map<Integer, String> caller = Fixtures.inputs("0", invalid[i]);
            List<Fixtures.Pair> before = Fixtures.beforeImage(caller);
            int entryBefore = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnBefore = function.attemptedReturns.size();
            FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                    () -> invoker.invoke(Fixtures.FUNCTION, caller), "suffix variant " + invalid[i]);
            Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", 0, invalid[i]);
            assertTrue(Fixtures.hasCause(failure, jakarta.json.stream.JsonParsingException.class), invalid[i]);
            assertSame(function, registry.resolve(Fixtures.FUNCTION));
            assertEquals(0, function.entries.get() - entryBefore, invalid[i]);
            assertEquals(0, function.acceptedCalls.get() - acceptedBefore, invalid[i]);
            assertEquals(0, function.attemptedReturns.size() - returnBefore, invalid[i]);
            assertEquals(before, Fixtures.pairs(caller), invalid[i]);
            for (String whitespace : whitespaceCharacters) {
                String value = prefixes[i] + whitespace;
                Map<Integer, String> corrected = Fixtures.inputs("0", value);
                List<Fixtures.Pair> correctedBefore = Fixtures.beforeImage(corrected);
                assertEquals("true", invoker.invoke(Fixtures.FUNCTION, corrected),
                        "whitespace control for " + invalid[i] + " + " + escape(whitespace));
                assertEquals(1, function.entries.get() - entryBefore,
                        "whitespace control for " + invalid[i] + " + " + escape(whitespace));
                assertEquals(1, function.acceptedCalls.get() - acceptedBefore);
                assertEquals(1, function.attemptedReturns.size() - returnBefore);
                assertEquals(List.of(new Fixtures.Pair(0, value)), function.observedArguments.getLast());
                assertEquals(value, function.acceptedArguments.getLast().getFirst().value());
                assertEquals(correctedBefore, Fixtures.pairs(corrected));
                entryBefore++;
                acceptedBefore++;
                returnBefore++;
            }
        }
    }

    /** Labels literal whitespace characters in a failing-case diagnostic. */
    private static String escape(String text) {
        return switch (text) {
            case "\t" -> "tab";
            case "\r" -> "CR";
            case "\n" -> "LF";
            default -> "space";
        };
    }
}
