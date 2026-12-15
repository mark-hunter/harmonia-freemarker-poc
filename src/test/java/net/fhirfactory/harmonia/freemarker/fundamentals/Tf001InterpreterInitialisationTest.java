package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.Configuration;
import freemarker.template.DefaultObjectWrapper;
import freemarker.template.Template;
import freemarker.template.TemplateExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TF-001: interpreter initialisation.
 *
 * <p>Shows that the FreeMarker {@link Configuration} built by {@link BaselineConfiguration} is the one actually in
 * effect, and that one configuration can serve several independently parsed templates.</p>
 */
@DisplayName("TF-001 Interpreter initialisation")
class Tf001InterpreterInitialisationTest {

    /**
     * TF-001-01: checks the runtime FreeMarker version and every baseline setting, then processes a trivial template.
     *
     * <p>{@code Configuration.getVersion()} reports the jar that is actually loaded. {@code getIncompatibleImprovements()}
     * reports the behaviour level selected by the constructor. They are independent and both must be 2.3.35.</p>
     */
    @Test
    @DisplayName("TF-001-01 Verify configuration")
    void tf001_01_verifyConfiguration() throws Exception {
        Configuration cfg = BaselineConfiguration.create();

        assertEquals("2.3.35", Configuration.getVersion().toString(), "runtime FreeMarker version");
        assertEquals(Configuration.VERSION_2_3_35, cfg.getIncompatibleImprovements(), "incompatible improvements");
        assertInstanceOf(DefaultObjectWrapper.class, cfg.getObjectWrapper(), "default object wrapper");
        assertEquals("UTF-8", cfg.getDefaultEncoding(), "default encoding");
        assertEquals(Locale.ROOT, cfg.getLocale(), "locale");
        assertSame(TemplateExceptionHandler.RETHROW_HANDLER, cfg.getTemplateExceptionHandler(), "exception handler");
        assertFalse(cfg.getLogTemplateExceptions(), "logTemplateExceptions");
        assertTrue(cfg.getWrapUncheckedExceptions(), "wrapUncheckedExceptions");
        assertFalse(cfg.isClassicCompatible(), "classic compatibility");

        Template template = new Template("TF-001-01.ftl", "ready", cfg);
        StringWriter out = new StringWriter();
        template.process(new HashMap<String, Object>(), out);

        assertEquals("ready", out.toString());
    }

    /**
     * TF-001-02: two templates built from different sources inherit the same configuration instance.
     *
     * <p>{@code ?c} ("computer format") prints a number without locale-specific grouping, so the expected output is
     * independent of formatting settings.</p>
     */
    @Test
    @DisplayName("TF-001-02 Reuse configuration")
    void tf001_02_reuseConfiguration() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template first = new Template("TF-001-02-first.ftl", "${n?c}", cfg);
        Template second = new Template("TF-001-02-second.ftl", "${(n+1)?c}", cfg);

        StringWriter firstOut = new StringWriter();
        first.process(new HashMap<>(Map.of("n", 3)), firstOut);
        StringWriter secondOut = new StringWriter();
        second.process(new HashMap<>(Map.of("n", 3)), secondOut);

        assertSame(cfg, first.getConfiguration());
        assertSame(cfg, second.getConfiguration());
        assertEquals("3", firstOut.toString());
        assertEquals("4", secondOut.toString());
    }
}
