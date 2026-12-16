package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-007 verifies exact Topic resolution without fallback or version inference. */
class Pf007FunctionResolutionTest {

    /** PF-007-01 resolves independently registered versions by exact Topic. */
    @Test
    @DisplayName("PF-007-01 Select exact function version")
    void pf007_01_selectExactVersion() {
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        RecordingFunction v1 = new RecordingFunction(Fixtures.DEFINITION);
        ProcessingFunctionDefinition def2 = new ProcessingFunctionDefinition(new Topic("pay/v2"), "Pay invoice",
                Fixtures.DEFINITION.parameters(), Fixtures.RETURN);
        RecordingFunction v2 = new RecordingFunction(def2);
        registry.register(v2);
        registry.register(v1);
        assertEquals(java.util.Set.of(new Topic("pay/v1"), new Topic("pay/v2")), registry.getRegisteredFunctionNames());
        assertSame(v1, registry.resolve(new Topic("pay/v1")));
        assertSame(v2, registry.resolve(new Topic("pay/v2")));
        assertSame(Fixtures.DEFINITION, registry.getDefinition(new Topic("pay/v1")));
        assertSame(def2, registry.getDefinition(new Topic("pay/v2")));
        assertEquals(0, v1.entries.get());
        assertEquals(0, v2.entries.get());
    }

    /** PF-007-02 rejects all unknown and null identities in both lookup operations. */
    @Test
    @DisplayName("PF-007-02 Refuse resolution fallback")
    void pf007_02_refuseFallback() {
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        RecordingFunction v1 = new RecordingFunction(Fixtures.DEFINITION);
        var v2 = new RecordingFunction(Fixtures.definition("pay/v2", Fixtures.DEFINITION.parameters(),
                SerialisationFormat.JSON));
        registry.register(v2);
        registry.register(v1);
        assertEquals(Set.of(Fixtures.FUNCTION, v2.definition.functionName()), registry.getRegisteredFunctionNames());
        for (Topic name : new Topic[]{new Topic("pay"), new Topic("pay/v3"), new Topic("Pay/v1"),
                new Topic("pay/v1 "), null}) {
            Set<Topic> namesBefore = registry.getRegisteredFunctionNames();
            FunctionResolutionException resolveFailure = assertThrows(FunctionResolutionException.class,
                    () -> registry.resolve(name));
            FunctionResolutionException definitionFailure = assertThrows(FunctionResolutionException.class,
                    () -> registry.getDefinition(name));
            if (name != null) {
                assertTrue(resolveFailure.getMessage().contains(name.value()));
                assertTrue(definitionFailure.getMessage().contains(name.value()));
            }
            assertEquals(namesBefore, registry.getRegisteredFunctionNames());
            assertSame(v1, registry.resolve(Fixtures.FUNCTION));
            assertSame(Fixtures.DEFINITION, registry.getDefinition(Fixtures.FUNCTION));
            assertSame(v2, registry.resolve(new Topic("pay/v2")));
            assertSame(v2.definition, registry.getDefinition(new Topic("pay/v2")));
            assertEquals(0, v1.entries.get());
            assertEquals(0, v2.entries.get());
        }
    }
}
