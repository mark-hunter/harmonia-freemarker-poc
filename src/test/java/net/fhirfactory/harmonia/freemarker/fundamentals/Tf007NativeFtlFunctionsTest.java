package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TF-007: native FTL functions.
 *
 * <p>{@code <#function name params>} defines a function in FTL itself. Its value comes from {@code <#return>}.
 * FreeMarker makes function and macro definitions available before the template body runs. Arguments bind by
 * position, and FreeMarker checks for missing ones only when the call executes.</p>
 */
@DisplayName("TF-007 Native FTL functions")
class Tf007NativeFtlFunctionsTest {

    /**
     * TF-007-01: the numeric result of one FTL function call is passed as an argument to another.
     */
    @Test
    @DisplayName("TF-007-01 Compose results")
    void tf007_01_composeResults() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-007-01.ftl",
                "<#function scale x y><#return x*y></#function>${scale(scale(n,2),4)?c}", cfg);

        StringWriter out = new StringWriter();
        template.process(new HashMap<>(Map.of("n", 3)), out);

        assertEquals("24", out.toString());
    }

    /**
     * TF-007-02: calling a two-parameter FTL function with one argument parses, then fails during processing. The
     * diagnostic names the missing parameter {@code y}. The check looks for the quoted name rather than the full
     * message wording.
     */
    @Test
    @DisplayName("TF-007-02 Omit required argument")
    void tf007_02_omitRequiredArgument() {
        Configuration cfg = BaselineConfiguration.create();
        Template template = assertDoesNotThrow(() -> new Template("TF-007-02.ftl",
                "<#function scale x y><#return x*y></#function>${scale(3)}", cfg), "parse must succeed");

        StringWriter out = new StringWriter();
        TemplateException failure = assertThrows(TemplateException.class,
                () -> template.process(new HashMap<String, Object>(), out));

        assertTrue(failure.getMessageWithoutStackTop().contains("\"y\""),
                "diagnostic must identify missing y: " + failure.getMessageWithoutStackTop());
        assertEquals("", out.toString());
    }
}
