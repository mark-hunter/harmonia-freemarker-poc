package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.Configuration;
import freemarker.template.Template;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TF-005: iterative processing.
 *
 * <p>{@code <#list>} iterates Java lists as FTL sequences and Java maps as FTL hashes. {@code <#sep>} emits its content
 * between items only. An {@code <#else>} directly inside {@code <#list>} runs only when there are no items.</p>
 */
@DisplayName("TF-005 Iterative processing")
class Tf005IterativeProcessingTest {

    /**
     * TF-005-01: list iteration keeps source order and duplicates.
     */
    @Test
    @DisplayName("TF-005-01 Preserve sequence order")
    void tf005_01_preserveSequenceOrder() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-005-01.ftl", "<#list xs as x>${x?c}<#sep>,</#list>", cfg);

        StringWriter out = new StringWriter();
        template.process(new HashMap<>(Map.of("xs", List.of(3, 1, 3))), out);

        assertEquals("3,1,3", out.toString());
    }

    /**
     * TF-005-02: an empty list runs only the {@code <#else>} fallback.
     */
    @Test
    @DisplayName("TF-005-02 Handle empty sequence")
    void tf005_02_handleEmptySequence() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-005-02.ftl", "<#list xs as x>item<#else>empty</#list>", cfg);

        StringWriter out = new StringWriter();
        template.process(new HashMap<>(Map.of("xs", List.of())), out);

        assertEquals("empty", out.toString());
    }

    /**
     * TF-005-03: {@code <#list m as k,v>} visits every key-value pair of a Java map.
     *
     * <p>The iteration order of a {@code HashMap} is unspecified, so the test splits the output into complete
     * {@code k=v;} records and sorts them in Java. The output must end in {@code ;} and contain exactly two records,
     * so no extra text can slip through.</p>
     */
    @Test
    @DisplayName("TF-005-03 Visit map entries")
    void tf005_03_visitMapEntries() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-005-03.ftl", "<#list m as k,v>${k}=${v?c};</#list>", cfg);
        Map<String, Object> m = new HashMap<>();
        m.put("b", 2);
        m.put("a", 1);

        StringWriter out = new StringWriter();
        template.process(new HashMap<>(Map.of("m", m)), out);

        String output = out.toString();
        assertTrue(output.endsWith(";"), "every record must be terminated: " + output);
        String[] records = output.substring(0, output.length() - 1).split(";", -1);
        Arrays.sort(records);
        assertEquals(List.of("a=1", "b=2"), List.of(records));
    }
}
