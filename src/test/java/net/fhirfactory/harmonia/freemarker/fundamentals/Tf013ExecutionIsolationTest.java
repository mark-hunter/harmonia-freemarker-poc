package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.core.Environment;
import freemarker.core.InvalidReferenceException;
import freemarker.template.Configuration;
import freemarker.template.Template;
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
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * TF-013: execution isolation.
 *
 * <p>Each processing call runs in a fresh {@link Environment}, which holds that call's FTL variables. FTL
 * assignments therefore never carry over to the next call. Java objects supplied in the model are different:
 * FreeMarker passes them through by reference, so any state they keep survives between calls, including calls
 * that fail.</p>
 */
@DisplayName("TF-013 Execution isolation")
class Tf013ExecutionIsolationTest {

    /**
     * TF-013-01: uses {@code createProcessingEnvironment} instead of {@code process}, so each call's
     * {@link Environment} can be inspected after it runs. {@code seen!"new"} prints {@code new} only when
     * {@code seen} is not yet defined in the current call.
     */
    @Test
    @DisplayName("TF-013-01 Inspect per-call state")
    void tf013_01_inspectPerCallState() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-013-01.ftl", "${seen!\"new\"}<#assign seen=id>${seen}", cfg);

        Map<String, Object> rootA = new HashMap<>(Map.of("id", "A"));
        StringWriter outA = new StringWriter();
        Environment envA = template.createProcessingEnvironment(rootA, outA);
        envA.process();

        Map<String, Object> rootB = new HashMap<>(Map.of("id", "B"));
        StringWriter outB = new StringWriter();
        Environment envB = template.createProcessingEnvironment(rootB, outB);
        envB.process();

        assertNotSame(envA, envB);
        assertEquals("newA", outA.toString());
        assertEquals("newB", outB.toString());
        assertEquals("A", assertInstanceOf(TemplateScalarModel.class, envA.getVariable("seen")).getAsString());
        assertEquals("B", assertInstanceOf(TemplateScalarModel.class, envB.getVariable("seen")).getAsString());
        assertFalse(rootA.containsKey("seen"));
        assertFalse(rootB.containsKey("seen"));
    }

    /**
     * TF-013-02: one {@link RecordDirective} is shared deliberately across two sequential calls. The first call
     * fails after the directive has run. The second call starts with fresh FTL state, so {@code n} is 1 again, but
     * the Java recorder still holds the first call's effect.
     */
    @Test
    @DisplayName("TF-013-02 Separate FTL scope from Java state")
    void tf013_02_separateFtlScopeFromJavaState() throws Exception {
        Configuration cfg = BaselineConfiguration.create();
        Template template = new Template("TF-013-02.ftl", "<#assign n=(n!0)+1><@record id=id qty=n/>${endValue}", cfg);
        RecordDirective sharedRecord = new RecordDirective();

        Map<String, Object> first = new HashMap<>();
        first.put("id", "A");
        first.put("record", sharedRecord);
        StringWriter firstOut = new StringWriter();
        assertThrows(InvalidReferenceException.class, () -> template.process(first, firstOut));

        Map<String, Object> second = new HashMap<>();
        second.put("id", "B");
        second.put("endValue", "ok");
        second.put("record", sharedRecord);
        StringWriter secondOut = new StringWriter();
        template.process(second, secondOut);

        assertEquals("", firstOut.toString());
        assertEquals("ok", secondOut.toString());
        assertEquals(2, sharedRecord.entryCount());
        assertEquals(List.of("(A,1)", "(B,1)"), sharedRecord.acceptedPairs());
    }
}
