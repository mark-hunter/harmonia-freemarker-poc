package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateModelException;
import freemarker.template.TemplateNumberModel;
import freemarker.template.TemplateScalarModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TF-008: Java-backed functions.
 *
 * <p>A Java object implementing {@code TemplateMethodModelEx}, placed in the data model, can be called from FTL
 * like a function: {@code subtract(a, b)}. Arguments are bound strictly by position and arrive as
 * {@code TemplateModel}s. Validation is the Java callback's own responsibility. Its {@code TemplateModelException}
 * propagates to the caller of {@code Template.process}.</p>
 */
@DisplayName("TF-008 Java-backed functions")
class Tf008JavaBackedFunctionsTest {

    /**
     * TF-008-01: swapping the argument order changes the result's sign, which proves positional binding.
     */
    @Test
    @DisplayName("TF-008-01 Preserve positions")
    void tf008_01_preservePositions() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-008-01.ftl", "${subtract(a,b)?c},${subtract(b,a)?c}", cfg);
        SubtractMethod subtract = new SubtractMethod();
        Map<String, Object> root = new HashMap<>();
        root.put("subtract", subtract);
        root.put("a", 9);
        root.put("b", 4);

        StringWriter out = new StringWriter();
        template.process(root, out);

        assertEquals("5,-5", out.toString());
        assertEquals(2, subtract.entries().size());
        assertEquals(List.of("(9,4)", "(4,9)"), subtract.acceptedPairs());
    }

    /**
     * TF-008-02: FreeMarker passes a single argument through unchanged. The Java arity check rejects it.
     */
    @Test
    @DisplayName("TF-008-02 Reject wrong arity")
    void tf008_02_rejectWrongArity() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-008-02.ftl", "${subtract(9)}", cfg);
        SubtractMethod subtract = new SubtractMethod();
        Map<String, Object> root = new HashMap<>();
        root.put("subtract", subtract);

        StringWriter out = new StringWriter();
        TemplateModelException failure = assertThrows(TemplateModelException.class, () -> template.process(root, out));

        assertTrue(failure.getMessage().contains("arity"), failure.getMessage());
        assertEquals(1, subtract.entries().size());
        assertTrue(subtract.acceptedPairs().isEmpty());
        assertEquals("", out.toString());
    }

    /**
     * TF-008-03: the FTL string literal {@code "9"} reaches Java as a scalar (string) model, not a number. FreeMarker
     * does no implicit conversion for Java-backed functions, so the Java type check rejects it.
     */
    @Test
    @DisplayName("TF-008-03 Reject wrong type")
    void tf008_03_rejectWrongType() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-008-03.ftl", "${subtract(\"9\",4)}", cfg);
        SubtractMethod subtract = new SubtractMethod();
        Map<String, Object> root = new HashMap<>();
        root.put("subtract", subtract);

        StringWriter out = new StringWriter();
        TemplateModelException failure = assertThrows(TemplateModelException.class, () -> template.process(root, out));

        assertEquals(1, subtract.entries().size());
        Object firstArgument = subtract.entries().get(0).get(0);
        assertInstanceOf(TemplateScalarModel.class, firstArgument);
        assertFalse(firstArgument instanceof TemplateNumberModel, "string literal must not arrive as a number");
        assertTrue(failure.getMessage().contains("number"), failure.getMessage());
        assertTrue(subtract.acceptedPairs().isEmpty());
        assertEquals("", out.toString());
    }
}
