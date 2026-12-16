package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-015 validates results after execution while preserving their original strings. */
class Pf015ReturnValidationTest {

    /** PF-015-01 preserves all valid JSON root forms and padded text. */
    @Test
    @DisplayName("PF-015-01 Preserve valid result text")
    void pf015_01_preserveResult() {
        RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        var invoker = new DefaultProcessingFunctionInvoker(registry);
        for (String result : new String[]{"{\"a\":[1,null]}", "[]", "\"Zoë\"", "-1.20e+3",
                "true", "false", "null", " { \"z\": 1.00, \"a\": 2 } "}) {
            function.result = ignored -> result;
            Map<Integer, String> caller = Fixtures.defaultInput();
            List<Fixtures.Pair> before = Fixtures.beforeImage(caller);
            int entriesBefore = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnsBefore = function.attemptedReturns.size();
            assertEquals(result, invoker.invoke(Fixtures.FUNCTION, caller));
            assertSame(function, registry.resolve(Fixtures.FUNCTION));
            assertEquals(1, function.entries.get() - entriesBefore, result);
            assertEquals(1, function.acceptedCalls.get() - acceptedBefore, result);
            assertEquals(1, function.attemptedReturns.size() - returnsBefore, result);
            assertEquals(result, function.attemptedReturns.getLast().value(), result);
            assertEquals(List.of(new Fixtures.Pair(0, "7")), function.observedArguments.getLast(), result);
            assertEquals(before, Fixtures.pairs(caller), result);
        }
        ProcessingFunctionDefinition xmlDefinition = Fixtures.defaultDefinition("pay/v1",
                Map.of(0, Fixtures.PARAMETER), SerialisationFormat.XML);
        RecordingFunction xmlFunction = new RecordingFunction(xmlDefinition);
        InMemoryProcessingFunctionRegistry xmlRegistry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(xmlRegistry, xmlFunction);
        DefaultProcessingFunctionInvoker xmlInvoker = new DefaultProcessingFunctionInvoker(xmlRegistry);
        for (String result : new String[]{"<r/>", "<?xml version=\"1.0\"?><r a='1'>A &amp; B</r>"}) {
            xmlFunction.result = ignored -> result;
            Map<Integer, String> xmlCaller = Fixtures.defaultInput();
            List<Fixtures.Pair> xmlBefore = Fixtures.beforeImage(xmlCaller);
            int entriesBefore = xmlFunction.entries.get();
            int acceptedBefore = xmlFunction.acceptedCalls.get();
            int returnsBefore = xmlFunction.attemptedReturns.size();
            assertEquals(result, xmlInvoker.invoke(xmlDefinition.functionName(), xmlCaller));
            assertSame(xmlFunction, xmlRegistry.resolve(xmlDefinition.functionName()));
            assertEquals(1, xmlFunction.entries.get() - entriesBefore, result);
            assertEquals(1, xmlFunction.acceptedCalls.get() - acceptedBefore, result);
            assertEquals(1, xmlFunction.attemptedReturns.size() - returnsBefore, result);
            assertEquals(result, xmlFunction.attemptedReturns.getLast().value(), result);
            assertEquals(List.of(new Fixtures.Pair(0, "7")), xmlFunction.observedArguments.getLast(), result);
            assertEquals(xmlBefore, Fixtures.pairs(xmlCaller), result);
        }
    }

    /** PF-015-02 rejects null and empty results after one function entry. */
    @Test
    @DisplayName("PF-015-02 Reject absent result")
    void pf015_02_absentResult() {
        for (SerialisationFormat outputFormat : SerialisationFormat.values()) {
            ProcessingFunctionDefinition definition = Fixtures.defaultDefinition("pay/v1",
                    Map.of(0, Fixtures.PARAMETER), outputFormat);
            RecordingFunction function = new RecordingFunction(definition);
            InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
            Fixtures.register(registry, function);
            DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
            Map<Integer, String> caller = Fixtures.defaultInput();
            for (String invalid : new String[]{null, ""}) {
                function.result = ignored -> invalid;
                List<Fixtures.Pair> before = Fixtures.beforeImage(caller);
                int entriesBefore = function.entries.get();
                int acceptedBefore = function.acceptedCalls.get();
                int returnsBefore = function.attemptedReturns.size();
                FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                        () -> invoker.invoke(definition.functionName(), caller),
                        outputFormat + (invalid == null ? " Java null" : " empty text"));
                Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", null, invalid);
                if (invalid != null) {
                    assertTrue(Fixtures.hasCause(failure, outputFormat == SerialisationFormat.JSON
                            ? jakarta.json.stream.JsonParsingException.class : org.xml.sax.SAXParseException.class));
                }
                assertSame(function, registry.resolve(definition.functionName()));
                assertEquals(1, function.entries.get() - entriesBefore);
                assertEquals(1, function.acceptedCalls.get() - acceptedBefore);
                assertEquals(1, function.attemptedReturns.size() - returnsBefore);
                assertEquals(new RecordingFunction.Attempt(invalid), function.attemptedReturns.getLast());
                assertEquals(before, Fixtures.pairs(caller));

                assertEquals(before, function.observedArguments.getLast());
                String valid = outputFormat == SerialisationFormat.JSON ? "true" : "<ok/>";
                function.result = ignored -> valid;
                Fixtures.assertSuccess(invoker, function, caller, List.of(new Fixtures.Pair(0, "7")), valid);
            }
        }
    }

    /** PF-015-03 rejects malformed, trailing and wrong-format results after execution. */
    @Test
    @DisplayName("PF-015-03 Check complete return representation")
    void pf015_03_completeResult() {
        for (SerialisationFormat outputFormat : SerialisationFormat.values()) {
            ProcessingFunctionDefinition definition = Fixtures.defaultDefinition("pay/v1",
                    Map.of(0, Fixtures.PARAMETER), outputFormat);
            RecordingFunction function = new RecordingFunction(definition);
            InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
            Fixtures.register(registry, function);
            DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
            String[] invalidResults = outputFormat == SerialisationFormat.JSON
                    ? new String[]{"[1,]", "{}{}", "null x", "<a/>"}
                    : new String[]{"<a>", "<a/><b/>", "<p:r/>", "true"};
            for (String invalid : invalidResults) {
                function.result = ignored -> invalid;
                Map<Integer, String> caller = Fixtures.defaultInput();
                List<Fixtures.Pair> before = Fixtures.beforeImage(caller);
                int entriesBefore = function.entries.get();
                int acceptedBefore = function.acceptedCalls.get();
                int returnsBefore = function.attemptedReturns.size();
                FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                        () -> invoker.invoke(definition.functionName(), caller),
                        outputFormat + " return variant " + invalid);
                Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", null, invalid);
                assertEquals(1, function.entries.get() - entriesBefore, invalid);
                assertEquals(1, function.acceptedCalls.get() - acceptedBefore, invalid);
                assertEquals(1, function.attemptedReturns.size() - returnsBefore, invalid);
                assertEquals(new RecordingFunction.Attempt(invalid), function.attemptedReturns.getLast(), invalid);
                assertEquals(before, Fixtures.pairs(caller), invalid);
                if (outputFormat == SerialisationFormat.JSON) {
                    assertTrue(Fixtures.hasCause(failure, jakarta.json.stream.JsonParsingException.class), invalid);
                } else {
                    assertTrue(Fixtures.hasCause(failure, org.xml.sax.SAXParseException.class), invalid);
                }

                assertEquals(before, function.observedArguments.getLast());
                String valid = outputFormat == SerialisationFormat.JSON ? "true" : "<ok/>";
                function.result = ignored -> valid;
                Fixtures.assertSuccess(invoker, function, caller, List.of(new Fixtures.Pair(0, "7")), valid);
            }
        }
    }

    /** PF-015-04 rejects DTDs on XML output and accepts inert hints. */
    @Test
    @DisplayName("PF-015-04 Secure XML output")
    void pf015_04_secureXmlOutput() throws Exception {
        String probe = ChildJvm.runProbe(XmlTargetProbe.class, "output");
        assertTrue(probe.contains("parser_calibration=observed"), probe);
        for (String label : new String[]{"bare-doctype", "external-dtd", "internal-only-dtd",
                "external-general-entity", "external-parameter-entity"}) {
            assertTrue(probe.contains("output_case=" + label + ":POST"), "output matrix variant " + label + ": " + probe);
        }
        assertTrue(probe.contains("output_case=xinclude-hint:accepted"), probe);
        assertTrue(probe.contains("output_case=schema-hint:accepted"), probe);
        assertTrue(probe.contains("output_case=plain-root:accepted"), probe);
    }
}
