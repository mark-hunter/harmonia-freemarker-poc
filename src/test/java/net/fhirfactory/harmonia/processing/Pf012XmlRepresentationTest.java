package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-012 checks namespace-aware, complete XML parsing and the no-DTD rule. */
class Pf012XmlRepresentationTest {

    /** Retains default Topics and description while selecting XML for the input position. */
    private ProcessingFunctionDefinition xmlDefinition() {
        return new ProcessingFunctionDefinition(Fixtures.FUNCTION, "Pay invoice",
                Map.of(0, Fixtures.parameter("amount", SerialisationFormat.XML, true)), Fixtures.RETURN);
    }

    /** PF-012-01 accepts standard complete XML and preserves source spelling. */
    @Test
    @DisplayName("PF-012-01 Accept well-formed XML")
    void pf012_01_acceptXml() {
        for (String value : new String[]{"<r/>", "<?xml version=\"1.0\"?><r a='1'>A &amp; B</r>"}) {
            ProcessingFunctionDefinition definition = xmlDefinition();
            RecordingFunction function = new RecordingFunction(definition);
            InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
            Fixtures.register(registry, function);
            DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
            Map<Integer, String> caller = Fixtures.inputs("0", value);
            List<Fixtures.Pair> before = Fixtures.beforeImage(caller);
            int entryBefore = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnBefore = function.attemptedReturns.size();
            assertEquals("true", invoker.invoke(definition.functionName(), caller));
            assertSame(function, registry.resolve(definition.functionName()));
            assertEquals(1, function.entries.get() - entryBefore, value);
            assertEquals(1, function.acceptedCalls.get() - acceptedBefore, value);
            assertEquals(1, function.attemptedReturns.size() - returnBefore, value);
            assertEquals(List.of(new Fixtures.Pair(0, value)), function.observedArguments.getLast(), value);
            assertEquals(value, function.acceptedArguments.getLast().getFirst().value(), value);
            assertEquals(before, Fixtures.pairs(caller), value);
            assertEquals("true", function.attemptedReturns.getLast().value(), value);
        }
    }

    /** PF-012-02 rejects empty, incomplete, multiple-root and namespace-invalid documents. */
    @Test
    @DisplayName("PF-012-02 Require complete XML document")
    void pf012_02_completeDocument() {
        ProcessingFunctionDefinition definition = xmlDefinition();
        RecordingFunction function = new RecordingFunction(definition);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
        for (String value : new String[]{"", "  ", "<r>", "<a></b>", "<a/><b/>", "<r/>tail", "<p:r/>"}) {
            Map<Integer, String> caller = Fixtures.inputs("0", value);
            List<Fixtures.Pair> before = Fixtures.beforeImage(caller);
            int entryBefore = function.entries.get();
            int acceptedBefore = function.acceptedCalls.get();
            int returnBefore = function.attemptedReturns.size();
            FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                    () -> invoker.invoke(definition.functionName(), caller), "malformed XML variant " + value);
            Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", 0, value);
            assertTrue(Fixtures.hasCause(failure, org.xml.sax.SAXParseException.class), value);
            assertSame(function, registry.resolve(definition.functionName()));
            assertEquals(0, function.entries.get() - entryBefore, value);
            assertEquals(0, function.acceptedCalls.get() - acceptedBefore, value);
            assertEquals(0, function.attemptedReturns.size() - returnBefore, value);
            assertEquals(before, Fixtures.pairs(caller), value);

            String bound = "<p:r xmlns:p=\"urn:test\"/>";
            Fixtures.assertSuccess(invoker, function, Fixtures.inputs("0", bound),
                    List.of(new Fixtures.Pair(0, bound)), "true");
        }
    }

    /** PF-012-03 rejects all internal and external DOCTYPE declarations. */
    @Test
    @DisplayName("PF-012-03 Block DTD declarations")
    void pf012_03_blockDtd() throws Exception {
        String probe = ChildJvm.runProbe(XmlTargetProbe.class, "input-dtd");
        assertTrue(probe.contains("parser_calibration=observed"), probe);
        for (String label : new String[]{"bare-doctype", "external-dtd", "internal-only-dtd",
                "external-general-entity", "external-parameter-entity"}) {
            assertTrue(probe.contains("input_case=" + label + ":PRE"), "input matrix variant " + label + ": " + probe);
        }
        assertTrue(probe.contains("input_case=plain-root:accepted"), probe);
    }

    /** PF-012-04 accepts inert XInclude and schema hints without processing them. */
    @Test
    @DisplayName("PF-012-04 Leave XML hints inert")
    void pf012_04_inertHints() throws Exception {
        String probe = ChildJvm.runProbe(XmlTargetProbe.class, "input-hints");
        assertTrue(probe.contains("parser_calibration=observed"), probe);
        assertTrue(probe.contains("input_case=xinclude-hint:accepted"), probe);
        assertTrue(probe.contains("input_case=schema-hint:accepted"), probe);
    }

    /** PF-012-05 preserves namespaces, CDATA and character-reference spelling at both boundaries. */
    @Test
    @DisplayName("PF-012-05 Preserve XML lexical form")
    void pf012_05_preserveXml() {
        String text = "<p:r xmlns:p=\"urn:pay\" p:id='7'><![CDATA[A < B]]>&amp;&lt;&gt;&apos;&quot;&#65;&#x41;</p:r>";
        ProcessingFunctionDefinition definition = new ProcessingFunctionDefinition(Fixtures.FUNCTION, "Pay invoice",
                Map.of(0, Fixtures.parameter("amount", SerialisationFormat.XML, true)),
                new FunctionReturn(new Topic("decision"), new Topic("DecisionShape"), SerialisationFormat.XML));
        RecordingFunction function = new RecordingFunction(definition);
        function.result = values -> values.get(0);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
        var expected = List.of(new Fixtures.Pair(0, text));
        Fixtures.assertSuccess(invoker, function, Fixtures.inputs("0", text), expected, text);

        String unbound = text.replace(" xmlns:p=\"urn:pay\"", "");
        Map<Integer, String> invalid = Fixtures.inputs("0", unbound);
        List<Fixtures.Pair> invalidBefore = Fixtures.beforeImage(invalid);
        int entriesBefore = function.entries.get();
        int acceptedBefore = function.acceptedCalls.get();
        int returnsBefore = function.attemptedReturns.size();
        FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                () -> invoker.invoke(definition.functionName(), invalid));
        Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", 0, unbound);
        assertSame(function, registry.resolve(Fixtures.FUNCTION));
        assertTrue(Fixtures.hasCause(failure, org.xml.sax.SAXParseException.class));
        assertEquals(0, function.entries.get() - entriesBefore);
        assertEquals(0, function.acceptedCalls.get() - acceptedBefore);
        assertEquals(0, function.attemptedReturns.size() - returnsBefore);
        assertEquals(invalidBefore, Fixtures.pairs(invalid));
        Fixtures.assertSuccess(invoker, function, Fixtures.inputs("0", text), expected, text);
    }
}
