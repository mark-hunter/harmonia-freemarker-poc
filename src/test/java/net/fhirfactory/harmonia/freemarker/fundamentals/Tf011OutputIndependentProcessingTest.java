package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateDirectiveModel;
import freemarker.template.TemplateMethodModelEx;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.io.Writer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * TF-011: output-independent processing. This is the direct evidence for the PoC question.
 *
 * <p>FTL controls which Java actions run, and with which values, while the caller retains no document. Java 21's
 * {@link Writer#nullWriter()} accepts and discards all characters. It has no buffer, so no text is retained on that
 * path. It cannot show whether FreeMarker produced and wrote text before it was discarded. The
 * {@link StringWriter} control runs show what would have been written.</p>
 */
@DisplayName("TF-011 Output-independent processing")
class Tf011OutputIndependentProcessingTest {

    /**
     * TF-011-01: FTL iteration and conditions select which directive calls happen, and the template emits no text.
     * The template is parsed once and run twice, each time with a fresh recorder and model.
     */
    @Test
    @DisplayName("TF-011-01 Process without text")
    void tf011_01_processWithoutText() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-011-01.ftl",
                "<#list xs as x><#if x gt 0><@record id=\"P\" qty=x/></#if></#list>", cfg);

        RecordDirective discardRecord = new RecordDirective();
        template.process(modelWithRecord(discardRecord), Writer.nullWriter());

        RecordDirective controlRecord = new RecordDirective();
        StringWriter control = new StringWriter();
        template.process(modelWithRecord(controlRecord), control);

        assertEquals(2, discardRecord.entryCount(), "null-writer run entries");
        assertEquals(List.of("(P,2)", "(P,3)"), discardRecord.acceptedPairs(), "null-writer run pairs");
        assertEquals(2, controlRecord.entryCount(), "control run entries");
        assertEquals(List.of("(P,2)", "(P,3)"), controlRecord.acceptedPairs(), "control run pairs");
        assertEquals("", control.toString(), "control writer");
    }

    /**
     * TF-011-02: the template does emit text ({@code start}, {@code end}). Discarding it through the null writer
     * leaves both the Java calculation and the Java action, which uses the calculated value, unchanged.
     */
    @Test
    @DisplayName("TF-011-02 Discard rendered text and retain effects")
    void tf011_02_discardRenderedTextAndRetainEffects() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-011-02.ftl",
                "start<#assign d=subtract(9,4)><@record id=\"D\" qty=d/>end", cfg);

        SubtractMethod controlSubtract = new SubtractMethod();
        RecordDirective controlRecord = new RecordDirective();
        StringWriter control = new StringWriter();
        template.process(model(controlSubtract, controlRecord), control);

        SubtractMethod discardSubtract = new SubtractMethod();
        RecordDirective discardRecord = new RecordDirective();
        template.process(model(discardSubtract, discardRecord), Writer.nullWriter());

        assertEquals("startend", control.toString(), "control text");
        assertEquals(1, controlSubtract.entries().size(), "control method entries");
        assertEquals(List.of("(9,4)"), controlSubtract.acceptedPairs(), "control method pair");
        assertEquals(1, controlRecord.entryCount(), "control directive entries");
        assertEquals(List.of("(D,5)"), controlRecord.acceptedPairs(), "control directive pair");
        assertEquals(1, discardSubtract.entries().size(), "discard method entries");
        assertEquals(List.of("(9,4)"), discardSubtract.acceptedPairs(), "discard method pair");
        assertEquals(1, discardRecord.entryCount(), "discard directive entries");
        assertEquals(List.of("(D,5)"), discardRecord.acceptedPairs(), "discard directive pair");
    }

    /**
     * TF-011-03: function-only output-independent processing.
     *
     * <p>Every Java action goes through the {@link TemplateMethodModelEx} {@code apply}. No custom directive is bound
     * or called. For each positive {@code x}:</p>
     * <ol>
     *     <li>{@code <#assign result=apply("P",x)>} calls Java with positional arguments and stores the structured
     *     return value (a Java map) in an FTL variable;</li>
     *     <li>{@code <#if result.success>} uses that returned value to decide whether to continue;</li>
     *     <li>{@code <#assign confirmation=apply("C",x)>} calls Java again. FTL never reads {@code confirmation}, but
     *     {@code <#assign>} evaluates its right-hand side eagerly, so the call still happens.</li>
     * </ol>
     *
     * <p>The template contains no interpolations, so nothing is written. The template is parsed once, then
     * processed with the null writer and with a {@link StringWriter}, each run using a fresh model and recorder.</p>
     */
    @Test
    @DisplayName("TF-011-03 Function-only output-independent processing")
    void tf011_03_functionOnlyOutputIndependentProcessing() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        String source = "<#list xs as x><#if x gt 0><#assign result=apply(\"P\",x)>"
                + "<#if result.success><#assign confirmation=apply(\"C\",x)></#if></#if></#list>";
        assertFalse(source.contains("<@"), "no custom directive invocation in the FTL");
        Template template = new Template("TF-011-03.ftl", source, cfg);
        List<String> expectedPairs = List.of("(P,2)", "(C,2)", "(P,3)", "(C,3)");

        ApplyMethod nullWriterApply = new ApplyMethod();
        Map<String, Object> nullWriterModel = functionOnlyModel(nullWriterApply);
        template.process(nullWriterModel, Writer.nullWriter());

        ApplyMethod stringWriterApply = new ApplyMethod();
        Map<String, Object> stringWriterModel = functionOnlyModel(stringWriterApply);
        StringWriter out = new StringWriter();
        template.process(stringWriterModel, out);

        for (Map<String, Object> model : List.of(nullWriterModel, stringWriterModel)) {
            assertEquals(Set.of("xs", "apply"), model.keySet(), "apply is the sole Java callback");
            assertInstanceOf(TemplateMethodModelEx.class, model.get("apply"));
            assertFalse(model.get("apply") instanceof TemplateDirectiveModel, "apply must not be a directive");
        }
        assertEquals(4, nullWriterApply.entryCount(), "null-writer run entries");
        assertEquals(expectedPairs, nullWriterApply.acceptedPairs(), "null-writer run pairs");
        assertEquals(4, stringWriterApply.entryCount(), "StringWriter run entries");
        assertEquals(expectedPairs, stringWriterApply.acceptedPairs(), "StringWriter run pairs");
        assertEquals("", out.toString(), "StringWriter output");
    }

    /**
     * @return a fresh TF-011-01 model containing {@code xs=[0,2,3]} and the given recorder
     */
    private static Map<String, Object> modelWithRecord(RecordDirective record) {
        Map<String, Object> root = new HashMap<>();
        root.put("xs", List.of(0, 2, 3));
        root.put("record", record);
        return root;
    }

    /**
     * @return a fresh TF-011-02 model containing the given callbacks
     */
    private static Map<String, Object> model(SubtractMethod subtract, RecordDirective record) {
        Map<String, Object> root = new HashMap<>();
        root.put("subtract", subtract);
        root.put("record", record);
        return root;
    }

    /**
     * @return a fresh TF-011-03 model containing only {@code xs=[0,2,3]} and {@code apply}
     */
    private static Map<String, Object> functionOnlyModel(ApplyMethod apply) {
        Map<String, Object> root = new HashMap<>();
        root.put("xs", List.of(0, 2, 3));
        root.put("apply", apply);
        return root;
    }
}
