package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/** PF-005 verifies that the default function name delegates to definition metadata. */
class Pf005FunctionIdentityTest {

    /** PF-005-01 derives exact versioned identity from the supplied definition. */
    @Test
    @DisplayName("PF-005-01 Derive function identity")
    void pf005_01_deriveIdentity() {
        ProcessingFunctionDefinition second = new ProcessingFunctionDefinition(new Topic("pay/v2"),
                "Pay invoice", Fixtures.DEFINITION.parameters(), Fixtures.RETURN);
        RecordingFunction v1 = new RecordingFunction(Fixtures.DEFINITION);
        RecordingFunction v2 = new RecordingFunction(second);
        ProcessingFunction contractV1 = v1;
        ProcessingFunction contractV2 = v2;
        assertEquals(Fixtures.DEFINITION, contractV1.getFunctionDefinition());
        assertEquals(Fixtures.FUNCTION, contractV1.getFunctionName());
        assertEquals(second, contractV2.getFunctionDefinition());
        assertEquals(new Topic("pay/v2"), contractV2.getFunctionName());
        assertNotEquals(contractV1.getFunctionName(), contractV2.getFunctionName());
    }
}