package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** PF-003 verifies that a result has one complete and fixed representation contract. */
class Pf003ReturnDefinitionTest {

    /** PF-003-01 distinguishes otherwise identical JSON and XML return definitions. */
    @Test
    @DisplayName("PF-003-01 Describe return representation")
    void pf003_01_describeReturn() {
        FunctionReturn json = Fixtures.RETURN;
        FunctionReturn xml = new FunctionReturn(json.returnConcept(), json.returnStructure(), SerialisationFormat.XML);
        assertEquals(new Topic("decision"), json.returnConcept());
        assertEquals(new Topic("DecisionShape"), json.returnStructure());
        assertEquals(json.returnConcept(), xml.returnConcept());
        assertEquals(json.returnStructure(), xml.returnStructure());
        assertEquals(SerialisationFormat.JSON, json.serialisationFormat());
        assertEquals(SerialisationFormat.XML, xml.serialisationFormat());
        assertNotEquals(json, xml);
    }

    /** PF-003-02 rejects every absent return field. */
    @Test
    @DisplayName("PF-003-02 Require complete return metadata")
    void pf003_02_requireMetadata() {
        Topic concept = new Topic("decision");
        Topic structure = new Topic("DecisionShape");
        assertThrows(IllegalArgumentException.class,
                () -> new FunctionReturn(null, structure, SerialisationFormat.JSON), "null concept");
        assertThrows(IllegalArgumentException.class,
                () -> new FunctionReturn(concept, null, SerialisationFormat.JSON), "null structure");
        assertThrows(IllegalArgumentException.class,
                () -> new FunctionReturn(concept, structure, null), "null format");
        assertEquals(Fixtures.RETURN, new FunctionReturn(concept, structure, SerialisationFormat.JSON));
    }
}