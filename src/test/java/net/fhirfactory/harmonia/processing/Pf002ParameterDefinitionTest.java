package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-002 verifies the immutable information contract for one input parameter. */
class Pf002ParameterDefinitionTest {

    /** PF-002-01 preserves exact metadata, format and mandatory status. */
    @Test
    @DisplayName("PF-002-01 Retain parameter metadata")
    void pf002_01_retainMetadata() {
        FunctionParameter required = Fixtures.PARAMETER;
        FunctionParameter optional = Fixtures.parameter(" note ", SerialisationFormat.XML, false);

        assertEquals("amount", required.parameterName());
        assertEquals(new Topic("Money"), required.parameterConcept());
        assertEquals(new Topic("AmountShape"), required.parameterStructure());
        assertEquals(SerialisationFormat.JSON, required.serialisationFormat());
        assertTrue(required.mandatory());
        assertEquals(" note ", optional.parameterName());
        assertEquals(new Topic("Money"), optional.parameterConcept());
        assertEquals(new Topic("AmountShape"), optional.parameterStructure());
        assertEquals(SerialisationFormat.XML, optional.serialisationFormat());
        assertFalse(optional.mandatory());
        assertEquals(java.util.Set.of(SerialisationFormat.JSON, SerialisationFormat.XML),
                java.util.Set.of(SerialisationFormat.values()));
    }

    /** PF-002-02 rejects every missing field and blank parameter names. */
    @Test
    @DisplayName("PF-002-02 Detect incomplete parameter definition")
    void pf002_02_rejectIncompleteParameter() {
        Topic money = new Topic("Money");
        Topic amountShape = new Topic("AmountShape");
        assertThrows(IllegalArgumentException.class, () -> new FunctionParameter(null,
                money, amountShape, SerialisationFormat.JSON, true), "null name");
        assertThrows(IllegalArgumentException.class, () -> new FunctionParameter("amount",
                null, amountShape, SerialisationFormat.JSON, true), "null concept");
        assertThrows(IllegalArgumentException.class, () -> new FunctionParameter("amount",
                money, null, SerialisationFormat.JSON, true), "null structure");
        assertThrows(IllegalArgumentException.class, () -> new FunctionParameter("amount",
                money, amountShape, null, true), "null format");
        assertThrows(IllegalArgumentException.class, () -> new FunctionParameter("", money,
                amountShape, SerialisationFormat.JSON, true), "empty name");
        assertThrows(IllegalArgumentException.class, () -> new FunctionParameter(" \t", money,
                amountShape, SerialisationFormat.JSON, true), "blank name");
        assertEquals(Fixtures.PARAMETER, Fixtures.parameter("amount", SerialisationFormat.JSON, true));
    }
}