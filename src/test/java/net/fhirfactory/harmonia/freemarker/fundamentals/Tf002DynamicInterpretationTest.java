package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.Configuration;
import freemarker.template.Template;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

/**
 * TF-002: dynamic interpretation.
 *
 * <p>FTL can be supplied at runtime as an in-memory Java {@code String}. Calling {@code new Template(name, source, cfg)}
 * parses it immediately. The template name is only a label for diagnostics. Direct construction bypasses the
 * configuration's template loader and cache, so two templates with the same name are completely independent.</p>
 */
@DisplayName("TF-002 Dynamic interpretation")
class Tf002DynamicInterpretationTest {

    /**
     * TF-002-01: interprets runtime text containing non-ASCII characters and keeps them through interpolation.
     */
    @Test
    @DisplayName("TF-002-01 Interpret runtime text")
    void tf002_01_interpretRuntimeText() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-002-01.ftl", "Hi ${name} ✓", cfg);

        StringWriter out = new StringWriter();
        template.process(new HashMap<>(Map.of("name", "Zoë")), out);

        assertEquals("Hi Zoë ✓", out.toString());
        assertEquals("TF-002-01.ftl", template.getName());
    }

    /**
     * TF-002-02: two different sources share one logical name. Each parsed template keeps its own expression when
     * the runs are interleaved A, B, A.
     */
    @Test
    @DisplayName("TF-002-02 Replace source")
    void tf002_02_replaceSource() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template a = new Template("TF-002-02.ftl", "${(x+1)?c}", cfg);
        Template b = new Template("TF-002-02.ftl", "${(x*2)?c}", cfg);

        assertNotSame(a, b);
        assertEquals(a.getName(), b.getName());
        assertEquals("5", run(a));
        assertEquals("8", run(b));
        assertEquals("5", run(a));
    }

    /**
     * Processes the template once with a fresh model {@code x=4} and a fresh writer.
     *
     * @param template the parsed template to reuse
     * @return the complete output
     */
    private static String run(Template template) throws Exception {
        StringWriter out = new StringWriter();
        template.process(new HashMap<>(Map.of("x", 4)), out);
        return out.toString();
    }
}
