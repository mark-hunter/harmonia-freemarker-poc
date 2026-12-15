package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateModelException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TF-009: Java-backed directives.
 *
 * <p>A Java {@code TemplateDirectiveModel} in the data model is called with {@code <@name param=value/>}. The trailing
 * {@code /} makes the call self-closing, so it has no nested body. Parameters are passed by name in a map, so their
 * source order does not matter. FreeMarker does not check parameter names against any declaration: unknown names
 * reach Java, and the callback decides whether to reject them.</p>
 */
@DisplayName("TF-009 Java-backed directives")
class Tf009JavaBackedDirectivesTest {

    /**
     * TF-009-01: two calls with the parameters in opposite source order decode to the same shape.
     */
    @Test
    @DisplayName("TF-009-01 Bind by name")
    void tf009_01_bindByName() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-009-01.ftl", "<@record id=\"A\" qty=2/><@record qty=3 id=\"B\"/>", cfg);
        RecordDirective record = new RecordDirective();
        Map<String, Object> root = new HashMap<>();
        root.put("record", record);

        StringWriter out = new StringWriter();
        template.process(root, out);

        assertEquals(2, record.entryCount());
        assertEquals(List.of("(A,2)", "(B,3)"), record.acceptedPairs());
        assertEquals(Arrays.asList(null, null), record.bodies(), "self-closing calls have no body");
        assertEquals(List.of(0, 0), record.loopVariableCounts(), "no loop variables declared");
        assertEquals("", out.toString());
    }

    /**
     * TF-009-02: an omitted required parameter is detected by Java, not by FreeMarker.
     */
    @Test
    @DisplayName("TF-009-02 Reject omission")
    void tf009_02_rejectOmission() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-009-02.ftl", "<@record id=\"A\"/>", cfg);
        RecordDirective record = new RecordDirective();
        Map<String, Object> root = new HashMap<>();
        root.put("record", record);

        StringWriter out = new StringWriter();
        TemplateModelException failure = assertThrows(TemplateModelException.class, () -> template.process(root, out));

        assertTrue(failure.getMessage().contains("missing-qty"), failure.getMessage());
        assertEquals(1, record.entryCount());
        assertTrue(record.acceptedPairs().isEmpty());
        assertEquals("", out.toString());
    }

    /**
     * TF-009-03: an undeclared parameter name reaches Java, which rejects it.
     */
    @Test
    @DisplayName("TF-009-03 Reject extra name")
    void tf009_03_rejectExtraName() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-009-03.ftl", "<@record id=\"A\" qty=2 extra=1/>", cfg);
        RecordDirective record = new RecordDirective();
        Map<String, Object> root = new HashMap<>();
        root.put("record", record);

        StringWriter out = new StringWriter();
        TemplateModelException failure = assertThrows(TemplateModelException.class, () -> template.process(root, out));

        assertTrue(failure.getMessage().contains("unknown-name"), failure.getMessage());
        assertEquals(1, record.entryCount());
        assertTrue(record.acceptedPairs().isEmpty());
        assertEquals("", out.toString());
    }
}
