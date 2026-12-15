package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.Configuration;
import freemarker.template.Template;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TF-003: variables and assignments.
 *
 * <p>FTL variables live in layered scopes. The data model (the Java map passed to {@code process}) is the lowest
 * layer. {@code <#assign>} writes to the template's main namespace and {@code <#local>} writes to the current
 * function or macro call. Neither writes back into the supplied Java map.</p>
 */
@DisplayName("TF-003 Variables and assignments")
class Tf003VariablesAndAssignmentsTest {

    /**
     * TF-003-01: {@code <#assign n=...>} shadows the data-model value {@code n} in the namespace, leaving the mutable
     * Java root map untouched.
     */
    @Test
    @DisplayName("TF-003-01 Shadow an input")
    void tf003_01_shadowAnInput() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-003-01.ftl", "<#assign n=n+1><#assign n=n*2>${n?c}", cfg);
        Map<String, Object> root = new HashMap<>();
        root.put("n", 2);

        StringWriter out = new StringWriter();
        template.process(root, out);

        assertEquals("6", out.toString());
        assertEquals(Map.of("n", 2), root);
    }

    /**
     * TF-003-02: {@code <#local>} inside a user-defined FTL function binds only for that call. After
     * {@code <#return>}, the namespace variable of the same name becomes visible again.
     */
    @Test
    @DisplayName("TF-003-02 Isolate a local")
    void tf003_02_isolateALocal() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-003-02.ftl",
                "<#assign x=\"outer\"><#function f><#local x=\"inner\"><#return x></#function>${f()}/${x}", cfg);
        Map<String, Object> root = new HashMap<>();

        StringWriter out = new StringWriter();
        template.process(root, out);

        assertEquals("inner/outer", out.toString());
        assertTrue(root.isEmpty(), "root must remain empty");
    }
}
