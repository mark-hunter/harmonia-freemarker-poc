package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.Configuration;
import freemarker.template.Template;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * TF-010: return-value handling.
 *
 * <p>A Java-backed function returns an ordinary Java object. FreeMarker wraps it with the configured object
 * wrapper: numbers become FTL numbers, maps become hashes, lists become sequences and {@code Boolean} becomes an FTL
 * boolean. A {@code null} return becomes a missing value, which only the {@code !} or {@code ??} operators accept.</p>
 */
@DisplayName("TF-010 Return-value handling")
class Tf010ReturnValueHandlingTest {

    /**
     * TF-010-01: a Java number is assigned to an FTL variable and then used in FTL arithmetic.
     */
    @Test
    @DisplayName("TF-010-01 Calculate with scalar")
    void tf010_01_calculateWithScalar() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-010-01.ftl", "<#assign delta=subtract(9,4)>${(delta*3)?c}", cfg);
        SubtractMethod subtract = new SubtractMethod();
        Map<String, Object> root = new HashMap<>();
        root.put("subtract", subtract);

        StringWriter out = new StringWriter();
        template.process(root, out);

        assertEquals(1, subtract.entries().size());
        assertEquals(List.of("(9,4)"), subtract.acceptedPairs());
        assertEquals("15", out.toString());
    }

    /**
     * TF-010-02: a structured Java result drives an FTL branch through its boolean and supplies a number through its
     * sequence. A {@code null} result selects the {@code !} fallback.
     */
    @Test
    @DisplayName("TF-010-02 Consume structured and absent results")
    void tf010_02_consumeStructuredAndAbsentResults() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-010-02.ftl",
                "<#assign r=lookup(\"A\")><#if r.active>${(r.values[1]+1)?c}</#if>/${lookup(\"Z\")!\"none\"}", cfg);
        LookupMethod lookup = new LookupMethod();
        Map<String, Object> root = new HashMap<>();
        root.put("lookup", lookup);

        StringWriter out = new StringWriter();
        template.process(root, out);

        assertEquals(2, lookup.entryCount());
        assertEquals(List.of("A", "Z"), lookup.keys());
        assertEquals("8/none", out.toString());
    }
}
