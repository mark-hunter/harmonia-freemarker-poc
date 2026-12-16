package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-008 verifies discovery snapshots and retained registered definitions. */
class Pf008FunctionDiscoveryTest {

    /** PF-008-01 returns immutable retained parameter metadata. */
    @Test
    @DisplayName("PF-008-01 Retrieve immutable definition")
    void pf008_01_retrieveDefinition() {
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
        registry.register(function);
        ProcessingFunctionDefinition first = registry.getDefinition(Fixtures.FUNCTION);
        Fixtures.assertImmutable(java.util.List.of(new Fixtures.Pair(0, Fixtures.PARAMETER)),
                Fixtures.probe(first.parameters(), Fixtures.parameter("other", SerialisationFormat.XML, false)));
        assertSame(first, registry.getDefinition(Fixtures.FUNCTION));
        assertSame(function, registry.resolve(Fixtures.FUNCTION));
        assertSame(first, function.getFunctionDefinition());
        assertEquals(Fixtures.DEFINITION, first);
        assertEquals(0, function.entries.get());
    }

    /** PF-008-02 exposes immutable point-in-time name sets. */
    @Test
    @DisplayName("PF-008-02 Freeze registered name sets")
    void pf008_02_freezeNames() {
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        var first = new RecordingFunction(Fixtures.DEFINITION);
        registry.register(first);
        var oldNames = registry.getRegisteredFunctionNames();
        var second = new RecordingFunction(Fixtures.definition("pay/v2", Fixtures.DEFINITION.parameters(),
                SerialisationFormat.JSON));
        registry.register(second);
        var newNames = registry.getRegisteredFunctionNames();
        var both = java.util.Set.of(Fixtures.FUNCTION, new Topic("pay/v2"));
        assertFrozen(oldNames, java.util.Set.of(Fixtures.FUNCTION));
        assertFrozen(newNames, both);
        assertEquals(both, registry.getRegisteredFunctionNames());
        assertEquals(0, first.entries.get());
        assertEquals(0, second.entries.get());
    }

    /** PF-008-03 confirms discovery reads the exact definition retained at registration. */
    @Test
    @DisplayName("PF-008-03 Retain registration metadata")
    void pf008_03_retainRegistrationMetadata() {
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
        assertEquals(0, function.definitionReads.get());
        assertSame(Fixtures.DEFINITION, function.getFunctionDefinition());
        int afterDirectRead = function.definitionReads.get();
        assertTrue(afterDirectRead > 0);
        registry.register(function);
        int afterRegistration = function.definitionReads.get();
        assertTrue(afterRegistration > afterDirectRead);
        assertSame(Fixtures.DEFINITION, registry.getDefinition(new Topic("pay/v1")));
        assertSame(Fixtures.DEFINITION, registry.getDefinition(new Topic("pay/v1")));
        assertEquals(afterRegistration, function.definitionReads.get());
        ProcessingFunctionDefinition second = new ProcessingFunctionDefinition(new Topic("pay/v2"), "Pay invoice",
                Fixtures.DEFINITION.parameters(), Fixtures.RETURN);
        var v2 = new RecordingFunction(second);
        registry.register(v2);
        assertSame(Fixtures.DEFINITION, registry.getDefinition(Fixtures.FUNCTION));
        assertSame(Fixtures.DEFINITION, registry.getDefinition(new Topic("pay/v1")));
        assertEquals(afterRegistration, function.definitionReads.get());
        assertSame(function, registry.resolve(Fixtures.FUNCTION));
        assertEquals(Fixtures.FUNCTION, function.getFunctionName());
        assertEquals(Fixtures.DEFINITION, function.getFunctionDefinition());
        assertTrue(function.definitionReads.get() > afterRegistration);
        assertEquals(0, function.entries.get());
        assertEquals(0, v2.entries.get());
    }

    /** Checks each specified change on mutable storage and the independent expected name set. */
    private static void assertFrozen(java.util.Set<Topic> target, java.util.Set<Topic> expected) {
        assertEquals(expected, target);
        var mutable = new java.util.LinkedHashSet<>(target);
        Topic added = new Topic("pay/v3");
        assertTrue(mutable.add(added));
        assertThrows(UnsupportedOperationException.class, () -> target.add(added));
        assertEquals(expected, target);
        assertTrue(mutable.remove(Fixtures.FUNCTION));
        assertThrows(UnsupportedOperationException.class, () -> target.remove(Fixtures.FUNCTION));
        assertEquals(expected, target);
        var control = new java.util.LinkedHashSet<>(target);
        var mutableIterator = control.iterator();
        var removed = mutableIterator.next();
        mutableIterator.remove();
        assertTrue(!control.contains(removed));
        var iterator = target.iterator();
        iterator.next();
        assertThrows(UnsupportedOperationException.class, iterator::remove);
        assertEquals(expected, target);
    }
}
