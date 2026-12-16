package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-006 verifies atomic validation and publication of function registrations. */
class Pf006FunctionRegistrationTest {

    /** PF-006-01 publishes the validated executable immediately. */
    @Test
    @DisplayName("PF-006-01 Publish registered capability")
    void pf006_01_publishCapability() {
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
        Fixtures.calibrateRejection();
        assertEquals(Set.of(), registry.getRegisteredFunctionNames());
        registry.register(function);
        assertEquals(Set.of(Fixtures.FUNCTION), registry.getRegisteredFunctionNames());
        assertSame(function, registry.resolve(new Topic("pay/v1")));
        assertSame(Fixtures.DEFINITION, registry.getDefinition(Fixtures.FUNCTION));
        assertEquals(0, function.entries.get());
        assertEquals(0, function.acceptedCalls.get());
        assertEquals(0, function.attemptedReturns.size());
    }

    /** PF-006-02 rejects duplicate identities without replacing existing bindings. */
    @Test
    @DisplayName("PF-006-02 Protect existing registration")
    void pf006_02_rejectDuplicate() {
        RecordingFunction registered = new RecordingFunction(Fixtures.DEFINITION);
        ProcessingFunctionDefinition changed = new ProcessingFunctionDefinition(
                Fixtures.FUNCTION, "Changed description", Fixtures.DEFINITION.parameters(), Fixtures.RETURN);
        for (RecordingFunction duplicate : new RecordingFunction[]{registered, new RecordingFunction(changed)}) {
            InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
            registry.register(registered);
            Set<Topic> namesBefore = registry.getRegisteredFunctionNames();
            ProcessingFunctionDefinition definitionBefore = registry.getDefinition(Fixtures.FUNCTION);
            var bindingBefore = registry.resolve(Fixtures.FUNCTION);
            assertSame(registered, bindingBefore);
            var failure = assertThrows(FunctionValidationException.class, () -> registry.register(duplicate));
            Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", null);
            assertEquals(Set.of(Fixtures.FUNCTION), namesBefore);
            assertEquals(namesBefore, registry.getRegisteredFunctionNames());
            assertSame(bindingBefore, registry.resolve(Fixtures.FUNCTION));
            assertSame(definitionBefore, registry.getDefinition(Fixtures.FUNCTION));
            assertEquals(0, registered.entries.get());
            assertEquals(0, duplicate.entries.get());
        }
    }

    /** PF-006-03 rejects null or inconsistent registration data without partial publication. */
    @Test
    @DisplayName("PF-006-03 Reject invalid registration")
    void pf006_03_rejectInvalidRegistration() {
        var candidateEntries = new java.util.concurrent.atomic.AtomicInteger();
        ProcessingFunction noDefinition = new ProcessingFunction() {
            /** Supplies the metadata selected for this registration trial. */
            @Override
            public ProcessingFunctionDefinition getFunctionDefinition() {
                return null;
            }

            /** Counts entry before inspecting arguments or producing a result. */
            @Override
            public String execute(Map<Integer, String> parameterSet) {
                candidateEntries.incrementAndGet();
                return "true";
            }
        };
        ProcessingFunction nullName = new ProcessingFunction() {
            /** Supplies the metadata selected for this registration trial. */
            @Override
            public ProcessingFunctionDefinition getFunctionDefinition() {
                return versionTwoDefinition();
            }

            /** Exercises the invalid identity path under test. */
            @Override
            public Topic getFunctionName() {
                return null;
            }

            /** Counts entry before inspecting arguments or producing a result. */
            @Override
            public String execute(Map<Integer, String> parameterSet) {
                candidateEntries.incrementAndGet();
                return "true";
            }
        };
        ProcessingFunction mismatch = new ProcessingFunction() {
            /** Supplies the metadata selected for this registration trial. */
            @Override
            public ProcessingFunctionDefinition getFunctionDefinition() {
                return versionTwoDefinition();
            }

            /** Exercises the invalid identity path under test. */
            @Override
            public Topic getFunctionName() {
                return new Topic("pay/v3");
            }

            /** Counts entry before inspecting arguments or producing a result. */
            @Override
            public String execute(Map<Integer, String> parameterSet) {
                candidateEntries.incrementAndGet();
                return "true";
            }
        };
        IllegalStateException identityFailure = new IllegalStateException("private getter detail");
        ProcessingFunction brokenIdentity = new ProcessingFunction() {
            /** Supplies the metadata selected for this registration trial. */
            @Override
            public ProcessingFunctionDefinition getFunctionDefinition() {
                return Fixtures.DEFINITION;
            }

            /** Exercises the invalid identity path under test. */
            @Override
            public Topic getFunctionName() {
                throw identityFailure;
            }

            /** Counts entry before inspecting arguments or producing a result. */
            @Override
            public String execute(Map<Integer, String> parameterSet) {
                candidateEntries.incrementAndGet();
                return "true";
            }
        };

        for (ProcessingFunction candidate : new ProcessingFunction[]{null, noDefinition, nullName, mismatch,
                brokenIdentity}) {
            InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
            RecordingFunction existing = new RecordingFunction(Fixtures.DEFINITION);
            registry.register(existing);
            Set<Topic> namesBefore = registry.getRegisteredFunctionNames();
            ProcessingFunctionDefinition definitionBefore = registry.getDefinition(Fixtures.FUNCTION);
            FunctionValidationException failure = assertThrows(FunctionValidationException.class,
                    () -> registry.register(candidate));
            if (candidate == mismatch) {
                assertTrue(failure.getMessage().contains("pay/v2"));
                assertTrue(failure.getMessage().contains("pay/v3"));
            } else if (candidate == nullName) {
                assertTrue(failure.getMessage().contains("pay/v2"));
            } else if (candidate == brokenIdentity) {
                Fixtures.assertDiagnostic(failure.getMessage(), "pay/v1", null, "private getter detail");
                assertSame(identityFailure, failure.getCause());
            }
            assertEquals(Set.of(Fixtures.FUNCTION), namesBefore);
            assertEquals(namesBefore, registry.getRegisteredFunctionNames());
            assertSame(existing, registry.resolve(Fixtures.FUNCTION));
            assertSame(definitionBefore, registry.getDefinition(Fixtures.FUNCTION));
            assertEquals(0, existing.entries.get());

            RecordingFunction validV2 = new RecordingFunction(versionTwoDefinition());
            registry.register(validV2);
            assertSame(validV2, registry.resolve(new Topic("pay/v2")));
            assertSame(existing, registry.resolve(Fixtures.FUNCTION));
            assertEquals(Set.of(Fixtures.FUNCTION, new Topic("pay/v2")), registry.getRegisteredFunctionNames());
            assertEquals(0, candidateEntries.get());
            assertEquals(0, existing.entries.get());
            assertEquals(0, validV2.entries.get());
        }
    }

    /** Builds the positive version-two registration control with default metadata. */
    private static ProcessingFunctionDefinition versionTwoDefinition() {
        return new ProcessingFunctionDefinition(new Topic("pay/v2"), "Pay invoice",
                Fixtures.DEFINITION.parameters(), Fixtures.RETURN);
    }
}
