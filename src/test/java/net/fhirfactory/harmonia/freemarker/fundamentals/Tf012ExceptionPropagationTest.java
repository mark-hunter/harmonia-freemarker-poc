package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.core.InvalidReferenceException;
import freemarker.core.ParseException;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateModelException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TF-012: exception propagation.
 *
 * <p>Separates the failure phases a host must tell apart:</p>
 * <ul>
 *     <li>parsing, where {@code new Template(...)} throws {@link ParseException}, an {@code IOException};</li>
 *     <li>interpretation, where {@code process} throws a {@link TemplateException} raised by FreeMarker itself;</li>
 *     <li>Java-backed failure, where {@code process} throws a {@link TemplateException} carrying the callback's cause.</li>
 * </ul>
 *
 * <p>With {@code RETHROW_HANDLER}, processing stops at the first error. Effects already completed by Java callbacks
 * remain, because FreeMarker has no rollback, and later calls never run. Construction and processing are asserted
 * in separate scopes.</p>
 */
@DisplayName("TF-012 Exception propagation")
class Tf012ExceptionPropagationTest {

    /**
     * TF-012-01: a syntax error is reported while the template is constructed, before any processing exists to call
     * Java. The diagnostic carries the template name and one-based line number. A separate valid template
     * then confirms that the same recorder can receive the call in the valid prefix.
     */
    @Test
    @DisplayName("TF-012-01 Locate syntax failure")
    void tf012_01_locateSyntaxFailure() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        RecordDirective record = new RecordDirective();
        Map<String, RecordDirective> model = Map.of("record", record);
        // Construction takes no root model. Expose its binding on this test's private configuration too.
        cfg.setSharedVariable("record", model.get("record"));
        assertSame(record, cfg.getSharedVariable("record"));

        ParseException failure = assertThrows(ParseException.class,
                () -> new Template("TF-012-01.ftl", "<@record id=\"A\" qty=1/><#if true>broken", cfg));

        assertEquals("TF-012-01.ftl", failure.getTemplateName());
        assertEquals(1, failure.getLineNumber());
        assertEquals(0, record.entryCount());

        Template control = new Template("TF-012-01-control.ftl", "<@record id=\"A\" qty=1/>", cfg);
        StringWriter out = new StringWriter();
        control.process(model, out);
        assertEquals(1, record.entryCount());
        assertEquals(List.of("(A,1)"), record.acceptedPairs());
        assertEquals("", out.toString());
    }

    /**
     * TF-012-02: a missing variable parses, but stops processing at the reference, before the directive call.
     */
    @Test
    @DisplayName("TF-012-02 Locate interpretation failure")
    void tf012_02_locateInterpretationFailure() {
        Configuration cfg = BaselineConfiguration.create();
        RecordDirective record = new RecordDirective();
        Template template = assertDoesNotThrow(
                () -> new Template("TF-012-02.ftl", "${missing}<@record id=\"A\" qty=1/>", cfg), "construction");
        Map<String, Object> root = new HashMap<>();
        root.put("record", record);

        StringWriter out = new StringWriter();
        InvalidReferenceException failure = assertThrows(InvalidReferenceException.class,
                () -> template.process(root, out));

        assertEquals("missing", failure.getBlamedExpressionString());
        assertEquals("TF-012-02.ftl", failure.getTemplateSourceName());
        assertEquals(Integer.valueOf(1), failure.getLineNumber());
        assertEquals("", out.toString());
        assertEquals(0, record.entryCount());
    }

    /**
     * TF-012-03: a Java function failure reaches the caller with its original cause. The directive after it never runs.
     */
    @Test
    @DisplayName("TF-012-03 Trace Java method failure")
    void tf012_03_traceJavaMethodFailure() {
        Configuration cfg = BaselineConfiguration.create();
        IllegalStateException cause = new IllegalStateException("TF-012-03 cause");
        FailMethod failMethod = new FailMethod(cause);
        RecordDirective record = new RecordDirective();
        Template template = assertDoesNotThrow(
                () -> new Template("TF-012-03.ftl", "${failMethod()}<@record id=\"A\" qty=1/>", cfg), "construction");
        Map<String, Object> root = new HashMap<>();
        root.put("failMethod", failMethod);
        root.put("record", record);

        StringWriter out = new StringWriter();
        TemplateException failure = assertThrows(TemplateException.class, () -> template.process(root, out));

        assertTrue(chainContainsInstanceOf(failure, TemplateModelException.class),
                "TemplateModelException at top or in chain");
        assertTrue(chainContainsSame(failure, cause), "original cause must be preserved by identity");
        assertEquals(1, failMethod.entryCount());
        assertEquals(0, record.entryCount());
        assertEquals("", out.toString());
    }

    /**
     * TF-012-04: a Java directive failure leaves the earlier effect {@code (A,1)} in place and prevents the later
     * {@code (B,2)} call. No compensation happens.
     */
    @Test
    @DisplayName("TF-012-04 Trace Java directive failure")
    void tf012_04_traceJavaDirectiveFailure() {
        Configuration cfg = BaselineConfiguration.create();
        IllegalStateException cause = new IllegalStateException("TF-012-04 cause");
        FailDirective failDirective = new FailDirective(cause);
        RecordDirective record = new RecordDirective();
        Template template = assertDoesNotThrow(() -> new Template("TF-012-04.ftl",
                "<@record id=\"A\" qty=1/><@failDirective/><@record id=\"B\" qty=2/>", cfg), "construction");
        Map<String, Object> root = new HashMap<>();
        root.put("failDirective", failDirective);
        root.put("record", record);

        StringWriter out = new StringWriter();
        TemplateException failure = assertThrows(TemplateException.class, () -> template.process(root, out));

        assertTrue(chainContainsInstanceOf(failure, TemplateModelException.class),
                "TemplateModelException at top or in chain");
        assertTrue(chainContainsSame(failure, cause), "original cause must be preserved by identity");
        assertEquals(1, failDirective.entryCount());
        assertEquals(1, record.entryCount());
        assertEquals(List.of("(A,1)"), record.acceptedPairs());
        assertEquals("", out.toString());
    }

    /**
     * Walks the cause chain, starting with the thrown exception itself.
     *
     * @return {@code true} if any element is an instance of {@code type}
     */
    private static boolean chainContainsInstanceOf(Throwable thrown, Class<? extends Throwable> type) {
        for (Throwable t = thrown; t != null; t = t.getCause()) {
            if (type.isInstance(t)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Walks the cause chain, starting with the thrown exception itself, allowing intervening wrappers.
     *
     * @return {@code true} if {@code expected} occurs in the chain by identity
     */
    private static boolean chainContainsSame(Throwable thrown, Throwable expected) {
        for (Throwable t = thrown; t != null; t = t.getCause()) {
            if (t == expected) {
                return true;
            }
        }
        return false;
    }
}
