package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.Configuration;
import freemarker.template.Template;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * TF-006: structured information.
 *
 * <p>Nested Java maps and lists become FTL hashes and sequences, navigated with {@code .key} and {@code [index]}. FTL
 * can build new hashes with {@code {"key": value}} literals. Those belong to FTL and never modify the Java input.</p>
 */
@DisplayName("TF-006 Structured information")
class Tf006StructuredInformationTest {

    /**
     * TF-006-01: derives a new FTL hash from nested input and checks that the whole Java input graph is unchanged.
     */
    @Test
    @DisplayName("TF-006-01 Derive nested data")
    void tf006_01_deriveNestedData() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-006-01.ftl",
                "<#assign result={\"total\":order.lines[0].qty+order.lines[1].qty}>${result.total?c}", cfg);
        Map<String, Object> root = new HashMap<>();
        root.put("order", mutableOrder());

        StringWriter out = new StringWriter();
        template.process(root, out);

        assertEquals("7", out.toString());
        assertEquals(Map.of("order", mutableOrder()), root, "entire input must be unchanged");
    }

    /**
     * Builds the TF-006-01 input from mutable Java collections. It is called twice so the expected value is built
     * independently of the processed instance.
     *
     * @return {@code {lines:[{qty:2},{qty:5}]}}
     */
    private static Map<String, Object> mutableOrder() {
        List<Map<String, Object>> lines = new ArrayList<>();
        lines.add(new HashMap<>(Map.of("qty", 2)));
        lines.add(new HashMap<>(Map.of("qty", 5)));
        Map<String, Object> order = new HashMap<>();
        order.put("lines", lines);
        return order;
    }

    /**
     * Supplies the three TF-006-02 cases: absent parent, present parent with a Java {@code null} leaf and a present leaf.
     *
     * @return named root models paired with expected output
     */
    static Stream<Arguments> tf006_02_cases() {
        Map<String, Object> nullLeafUser = new HashMap<>();
        nullLeafUser.put("name", null);
        Map<String, Object> nullLeafRoot = new HashMap<>();
        nullLeafRoot.put("user", nullLeafUser);

        Map<String, Object> presentRoot = new HashMap<>();
        presentRoot.put("user", new HashMap<>(Map.of("name", "Ada")));

        return Stream.of(
                Arguments.of(Named.of("absent parent", new HashMap<String, Object>()), "unknown"),
                Arguments.of(Named.of("null leaf", nullLeafRoot), "unknown"),
                Arguments.of(Named.of("present leaf", presentRoot), "Ada"));
    }

    /**
     * TF-006-02: {@code (user.name)!"unknown"} puts the default operator after a parenthesised path. That makes
     * the default cover a missing {@code user} as well as a missing or {@code null} {@code name}. Without the
     * parentheses, only the last step would be protected.
     *
     * @param root     the data model for this case
     * @param expected the complete expected output
     */
    @ParameterizedTest(name = "TF-006-02 [{index}] {0} -> {1}")
    @MethodSource("tf006_02_cases")
    @DisplayName("TF-006-02 Distinguish absent and present paths")
    void tf006_02_distinguishAbsentAndPresentPaths(Map<String, Object> root, String expected) throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-006-02.ftl", "${(user.name)!\"unknown\"}", cfg);

        StringWriter out = new StringWriter();
        template.process(root, out);

        assertEquals(expected, out.toString());
    }
}
