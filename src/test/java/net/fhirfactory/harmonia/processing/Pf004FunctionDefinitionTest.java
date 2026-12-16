package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-004 verifies definition completeness, sparse positions and defensive ownership. */
class Pf004FunctionDefinitionTest {

    /** PF-004-01 copies mutable inputs and exposes an unmodifiable parameter map. */
    @Test
    @DisplayName("PF-004-01 Isolate definition snapshot")
    void pf004_01_isolateDefinition() {
        LinkedHashMap<Integer, FunctionParameter> source = new LinkedHashMap<>();
        source.put(0, Fixtures.PARAMETER);
        ProcessingFunctionDefinition definition = new ProcessingFunctionDefinition(
                Fixtures.FUNCTION, "Pay invoice", source, Fixtures.RETURN);
        var replacement = Fixtures.parameter("replacement", SerialisationFormat.JSON, true);
        var other = Fixtures.parameter("other", SerialisationFormat.XML, false);
        assertEquals(Fixtures.DEFINITION, definition);
        source.put(0, replacement);
        assertEquals(Map.of(0, replacement), source);
        assertEquals(Fixtures.DEFINITION, definition);
        source.put(1, other);
        assertEquals(Map.of(0, replacement, 1, other), source);
        assertEquals(Fixtures.DEFINITION, definition);
        source.clear();
        assertTrue(source.isEmpty());
        assertEquals(Fixtures.DEFINITION, definition);
        Fixtures.assertImmutable(List.of(new Fixtures.Pair(0, Fixtures.PARAMETER)),
                Fixtures.probe(definition.parameters(), replacement));
        assertEquals(List.of("functionName", "description", "parameters", "returnDefinition"),
                java.util.Arrays.stream(ProcessingFunctionDefinition.class.getRecordComponents())
                        .map(java.lang.reflect.RecordComponent::getName).toList());
        assertTrue(java.util.Arrays.stream(ProcessingFunctionDefinition.class.getRecordComponents())
                .noneMatch(component -> ProcessingFunction.class.isAssignableFrom(component.getType())));
        assertTrue(java.util.Arrays.stream(ProcessingFunctionDefinition.class.getDeclaredFields())
                .noneMatch(field -> ProcessingFunction.class.isAssignableFrom(field.getType())));
    }

    /** PF-004-02 rejects duplicate exact names but accepts case and whitespace variants. */
    @Test
    @DisplayName("PF-004-02 Enforce unique parameter names")
    void pf004_02_uniqueNames() {
        FunctionParameter optional = Fixtures.parameter("amount", SerialisationFormat.XML, false);
        Map<Integer, FunctionParameter> duplicateNames = Map.of(0, Fixtures.PARAMETER, 1, optional);
        assertThrows(IllegalArgumentException.class,
                () -> new ProcessingFunctionDefinition(Fixtures.FUNCTION, "Pay invoice",
                        duplicateNames, Fixtures.RETURN));
        for (String distinctName : new String[]{"Amount", " amount "}) {
            ProcessingFunctionDefinition distinct = new ProcessingFunctionDefinition(Fixtures.FUNCTION, "Pay invoice",
                    Map.of(0, Fixtures.PARAMETER, 1, Fixtures.parameter(distinctName, SerialisationFormat.XML, false)),
                    Fixtures.RETURN);
            assertEquals(Map.of(0, Fixtures.PARAMETER, 1,
                    Fixtures.parameter(distinctName, SerialisationFormat.XML, false)), distinct.parameters());
            assertEquals(Set.of(0, 1), distinct.parameters().keySet());
            assertEquals(distinctName, distinct.parameters().get(1).parameterName());
        }
    }

    /** PF-004-03 rejects absent metadata, invalid descriptions and invalid positions. */
    @Test
    @DisplayName("PF-004-03 Check definition completeness")
    void pf004_03_checkCompleteness() {
        Map<Integer, FunctionParameter> defaultParameters = Map.of(0, Fixtures.PARAMETER);
        Map<Integer, FunctionParameter> negativePosition = Map.of(-1, Fixtures.PARAMETER);
        Map<Integer, FunctionParameter> nullKey = nullKeyMap();
        Map<Integer, FunctionParameter> nullValue = nullValueMap();
        assertThrows(IllegalArgumentException.class,
                () -> new ProcessingFunctionDefinition(null, "Pay invoice", defaultParameters, Fixtures.RETURN));
        assertThrows(IllegalArgumentException.class,
                () -> new ProcessingFunctionDefinition(Fixtures.FUNCTION, null, defaultParameters, Fixtures.RETURN));
        assertThrows(IllegalArgumentException.class,
                () -> new ProcessingFunctionDefinition(Fixtures.FUNCTION, " ", defaultParameters, Fixtures.RETURN));
        assertThrows(IllegalArgumentException.class,
                () -> new ProcessingFunctionDefinition(Fixtures.FUNCTION, "", defaultParameters, Fixtures.RETURN));
        assertThrows(IllegalArgumentException.class,
                () -> new ProcessingFunctionDefinition(Fixtures.FUNCTION, "Pay invoice", null, Fixtures.RETURN));
        assertThrows(IllegalArgumentException.class,
                () -> new ProcessingFunctionDefinition(Fixtures.FUNCTION, "Pay invoice",
                        negativePosition, Fixtures.RETURN));
        assertThrows(IllegalArgumentException.class,
                () -> new ProcessingFunctionDefinition(Fixtures.FUNCTION, "Pay invoice", nullKey, Fixtures.RETURN));
        assertThrows(IllegalArgumentException.class,
                () -> new ProcessingFunctionDefinition(Fixtures.FUNCTION, "Pay invoice", nullValue, Fixtures.RETURN));
        assertThrows(IllegalArgumentException.class,
                () -> new ProcessingFunctionDefinition(Fixtures.FUNCTION, "Pay invoice", defaultParameters, null));
        ProcessingFunctionDefinition valid = new ProcessingFunctionDefinition(
                Fixtures.FUNCTION, "Pay invoice", Map.of(0, Fixtures.PARAMETER), Fixtures.RETURN);
        assertEquals(Map.of(0, Fixtures.PARAMETER), valid.parameters());
    }

    /** PF-004-04 permits zero-parameter and sparse definitions without inferred slots. */
    @Test
    @DisplayName("PF-004-04 Check sparse position domain")
    void pf004_04_checkPositionDomain() {
        ProcessingFunctionDefinition empty = new ProcessingFunctionDefinition(
                Fixtures.FUNCTION, "Pay invoice", Map.of(), Fixtures.RETURN);
        ProcessingFunctionDefinition sparse = new ProcessingFunctionDefinition(Fixtures.FUNCTION, "Pay invoice",
                Map.of(0, Fixtures.PARAMETER, 10, Fixtures.parameter("ten", SerialisationFormat.XML, false)),
                Fixtures.RETURN);
        assertEquals(Map.of(), empty.parameters());
        assertEquals(Fixtures.RETURN, empty.returnDefinition());
        assertEquals(Map.of(0, Fixtures.PARAMETER, 10, Fixtures.parameter("ten", SerialisationFormat.XML, false)),
                sparse.parameters());
        assertEquals(Fixtures.FUNCTION, sparse.functionName());
        assertEquals("Pay invoice", sparse.description());
        assertEquals(Fixtures.RETURN, sparse.returnDefinition());
    }

    /** Creates a null-key map because immutable factory maps reject null before the constructor under test. */
    private static Map<Integer, FunctionParameter> nullKeyMap() {
        Map<Integer, FunctionParameter> map = new LinkedHashMap<>();
        map.put(null, Fixtures.PARAMETER);
        return map;
    }

    /** Creates a null-value map for the same constructor-boundary reason as the null-key variant. */
    private static Map<Integer, FunctionParameter> nullValueMap() {
        Map<Integer, FunctionParameter> map = new LinkedHashMap<>();
        map.put(0, null);
        return map;
    }
}
