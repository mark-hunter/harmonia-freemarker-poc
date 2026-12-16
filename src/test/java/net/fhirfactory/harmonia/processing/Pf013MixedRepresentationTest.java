package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-013 verifies each parameter is checked against its own declared format. */
class Pf013MixedRepresentationTest {

    /** Builds the default function and return metadata with a JSON amount and mandatory XML note. */
    private ProcessingFunctionDefinition definition() {
        return Fixtures.definition("pay/v1", Map.of(
                0, Fixtures.PARAMETER,
                1, Fixtures.parameter("note", SerialisationFormat.XML, true)), SerialisationFormat.XML);
    }

    /** PF-013-01 passes independent JSON and XML strings through unchanged. */
    @Test
    @DisplayName("PF-013-01 Preserve mixed representations")
    void pf013_01_preserveMixed() {
        RecordingFunction function = new RecordingFunction(definition());
        function.result = ignored -> "<ok/>";
        ProcessingFunctionDefinition definition = definition();
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
        String json = " { \"z\": 1.00, \"a\": \"\\u0041\" } ";
        String xml = "<n a='1'/>";
        Map<Integer, String> values = Fixtures.inputs("1", xml, "0", json);
        List<Fixtures.Pair> before = Fixtures.beforeImage(values);
        int entriesBefore = function.entries.get();
        int acceptedBefore = function.acceptedCalls.get();
        int returnsBefore = function.attemptedReturns.size();
        String result = invoker.invoke(definition.functionName(), values);
        assertSame(function, registry.resolve(definition.functionName()));
        assertEquals("<ok/>", result);
        List<Fixtures.Pair> expected = List.of(new Fixtures.Pair(0, json), new Fixtures.Pair(1, xml));
        assertEquals(expected, function.observedArguments.getFirst());
        assertEquals(expected, function.acceptedArguments.getFirst());
        assertEquals(before, Fixtures.pairs(values));
        assertEquals(1, function.entries.get() - entriesBefore);
        assertEquals(1, function.acceptedCalls.get() - acceptedBefore);
        assertEquals(1, function.attemptedReturns.size() - returnsBefore);
        assertEquals("<ok/>", function.attemptedReturns.getFirst().value());
    }

    /** PF-013-02 rejects format substitution independently at both positions. */
    @Test
    @DisplayName("PF-013-02 Enforce declared representations")
    void pf013_02_enforceFormats() {
        ProcessingFunctionDefinition definition = definition();
        RecordingFunction function = new RecordingFunction(definition);
        function.result = ignored -> "<ok/>";
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        var invoker = new DefaultProcessingFunctionInvoker(registry);
        String json = " { \"z\": 1.00, \"a\": \"\\u0041\" } ";
        String xml = "<n a='1'/>";
        List<Map<Integer, String>> invalidCases = List.of(
                Fixtures.inputs("1", xml, "0", "<r/>"),
                Fixtures.inputs("1", "true", "0", json),
                Fixtures.inputs("1", json, "0", xml));
        int[] invalidPositions = {0, 1, 0};
        for (int variant = 0; variant < invalidCases.size(); variant++) {
            int invalidPosition = invalidPositions[variant];
            Map<Integer, String> invalid = invalidCases.get(variant);
            List<Fixtures.Pair> before = Fixtures.beforeImage(invalid);
            int entriesBefore = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnsBefore = function.attemptedReturns.size();
            FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                    () -> invoker.invoke(definition.functionName(), invalid),
                    "format-swap variant " + variant + " at position " + invalidPosition);
            Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", invalidPosition,
                    invalid.get(invalidPosition));
            assertTrue(Fixtures.hasCause(failure, invalidPosition == 0
                    ? jakarta.json.stream.JsonParsingException.class : org.xml.sax.SAXParseException.class));
            assertSame(function, registry.resolve(definition.functionName()));
            assertEquals(0, function.entries.get() - entriesBefore);
            assertEquals(0, function.acceptedCalls.get() - acceptedBefore);
            assertEquals(0, function.attemptedReturns.size() - returnsBefore);
            assertEquals(before, Fixtures.pairs(invalid));

            Fixtures.assertSuccess(invoker, function, Fixtures.inputs("1", xml, "0", json),
                    List.of(new Fixtures.Pair(0, json), new Fixtures.Pair(1, xml)), "<ok/>");
        }
    }
}
