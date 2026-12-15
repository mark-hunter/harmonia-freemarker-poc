package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.core.NonBooleanException;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * TF-004: conditional processing.
 *
 * <p>{@code <#if>/<#elseif>/<#else>} selects exactly one branch. FTL spells comparison operators as {@code lt}, {@code gt}
 * and so on, so they do not clash with tag brackets. Conditions must evaluate to real booleans: FTL does not treat
 * the string {@code "true"} as truthy.</p>
 */
@DisplayName("TF-004 Conditional processing")
class Tf004ConditionalProcessingTest {

    /**
     * TF-004-01: one call per value of {@code n}. Each call must emit exactly the branch text for that value.
     *
     * @param n        the integer input
     * @param expected the complete expected output
     */
    @ParameterizedTest(name = "TF-004-01 [{index}] n={0} -> {1}")
    @CsvSource({"-1, low", "0, zero", "1, high"})
    @DisplayName("TF-004-01 Select branches")
    void tf004_01_selectBranches(int n, String expected) throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-004-01.ftl",
                "<#if n lt 0>low<#elseif n == 0>zero<#else>high</#if>", cfg);

        StringWriter out = new StringWriter();
        template.process(new HashMap<>(Map.of("n", n)), out);

        assertEquals(expected, out.toString());
    }

    /**
     * TF-004-02: a string value used as a condition parses, but processing fails with {@link NonBooleanException}.
     * The type check happens only at evaluation time.
     */
    @Test
    @DisplayName("TF-004-02 Reject a string condition")
    void tf004_02_rejectAStringCondition() {
        Configuration cfg = BaselineConfiguration.create();
        Template template = assertDoesNotThrow(
                () -> new Template("TF-004-02.ftl", "<#if flag>yes<#else>no</#if>", cfg), "parse must succeed");

        StringWriter out = new StringWriter();
        assertThrows(NonBooleanException.class,
                () -> template.process(new HashMap<>(Map.of("flag", "true")), out));
        assertEquals("", out.toString());
    }
}
