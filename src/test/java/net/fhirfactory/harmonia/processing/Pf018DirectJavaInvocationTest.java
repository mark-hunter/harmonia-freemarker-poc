package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PF-018 proves the API can be used directly and on a restricted JVM classpath. */
class Pf018DirectJavaInvocationTest {

    /** PF-018-01 verifies the isolated caller and dependency boundaries without FreeMarker or CDI. */
    @Test
    @DisplayName("PF-018-01 Run on independent classpath")
    void pf018_01_independentClasspath() throws Exception {
        String childOutput = ChildJvm.runProbe(IndependentJavaCaller.class);
        assertTrue(childOutput.contains("freemarker_absent=true"), childOutput);
        assertTrue(childOutput.contains("cdi_absent=true"), childOutput);
        assertTrue(childOutput.contains("json_provider=org.eclipse.parsson.JsonProviderImpl"), childOutput);
        assertTrue(childOutput.contains("direct_input=[0=7]"), childOutput);
        assertTrue(childOutput.contains("direct_result=true"), childOutput);
        assertTrue(childOutput.contains("mediated_input=[0=7]"), childOutput);
        assertTrue(childOutput.contains("mediated_result=true"), childOutput);
        assertTrue(childOutput.contains("accepted_count=2"), childOutput);
        assertTrue(childOutput.contains("entry_count=2"), childOutput);

        Path jdeps = Path.of(System.getProperty("java.home"), "bin", "jdeps");
        Path classes = Path.of(ProcessingFunction.class.getProtectionDomain().getCodeSource()
                .getLocation().toURI());
        String separator = System.getProperty("path.separator");
        String jsonApi = jakarta.json.Json.class.getProtectionDomain().getCodeSource().getLocation().toURI().getPath();
        String jsonProvider = jakarta.json.spi.JsonProvider.provider().getClass().getProtectionDomain()
                .getCodeSource().getLocation().toURI().getPath();
        List<String> command = List.of(jdeps.toString(), "--multi-release", "21", "--class-path",
                jsonApi + separator + jsonProvider,
                classes.resolve("net/fhirfactory/harmonia/processing").toString());
        String dependencyOutput = ChildJvm.runCommand("jdeps ProcessingFunction API", command);
        assertEquals(false, dependencyOutput.toLowerCase(java.util.Locale.ROOT).contains("freemarker"), dependencyOutput);
        assertEquals(false, dependencyOutput.contains("jakarta.enterprise"), dependencyOutput);
        assertTrue(dependencyOutput.contains("->"), dependencyOutput);
    }

    /** PF-018-02 compares direct bypass with framework-mediated input and return validation. */
    @Test
    @DisplayName("PF-018-02 Compare direct and mediated validation")
    void pf018_02_compareDirectAndMediatedValidation() {
        RecordingFunction function = new RecordingFunction(Fixtures.DEFINITION);
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        Fixtures.register(registry, function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);

        Map<Integer, String> malformedInput = Fixtures.inputs("0", "[");
        List<Fixtures.Pair> directInputBefore = Fixtures.beforeImage(malformedInput);
        int entriesBefore = function.entries.get();
        int acceptedBefore = function.acceptedCalls.get();
        int returnsBefore = function.attemptedReturns.size();
        assertEquals("true", function.execute(malformedInput));
        assertEquals(1, function.entries.get() - entriesBefore);
        assertEquals(1, function.acceptedCalls.get() - acceptedBefore);
        assertEquals(1, function.attemptedReturns.size() - returnsBefore);
        assertEquals(List.of(new Fixtures.Pair(0, "[")),
                function.observedArguments.getLast());
        assertEquals(directInputBefore, Fixtures.pairs(malformedInput));

        var mediatedBefore = Fixtures.beforeImage(malformedInput);
        FunctionValidationException inputFailure = assertThrows(FunctionValidationException.class,
                () -> invoker.invoke(Fixtures.FUNCTION, malformedInput));
        Fixtures.assertDiagnostic(inputFailure.getMessage(), "pay/v1", 0, "[");
        assertSame(function, registry.resolve(Fixtures.FUNCTION));
        assertEquals(0, function.entries.get() - entriesBefore - 1);
        assertEquals(0, function.acceptedCalls.get() - acceptedBefore - 1);
        assertEquals(0, function.attemptedReturns.size() - returnsBefore - 1);
        assertEquals(mediatedBefore, Fixtures.pairs(malformedInput));
        assertTrue(Fixtures.hasCause(inputFailure, jakarta.json.stream.JsonParsingException.class));
        var expected = List.of(new Fixtures.Pair(0, "7"));
        Fixtures.assertSuccess(invoker, function, Fixtures.defaultInput(), expected, "true");

        function.result = ignored -> "{";
        Map<Integer, String> validInput = Fixtures.defaultInput();
        var directBefore = Fixtures.beforeImage(validInput);
        int directReturnEntries = function.entries.get();
        int directReturnAccepted = function.acceptedCalls.get();
        int directReturnAttempts = function.attemptedReturns.size();
        assertEquals("{", function.execute(validInput));
        assertEquals(1, function.entries.get() - directReturnEntries);
        assertEquals(1, function.acceptedCalls.get() - directReturnAccepted);
        assertEquals(1, function.attemptedReturns.size() - directReturnAttempts);

        assertEquals(expected, function.observedArguments.getLast());
        assertEquals(directBefore, Fixtures.pairs(validInput));
        var returnBefore = Fixtures.beforeImage(validInput);
        int mediatedEntries = function.entries.get();
        int mediatedAccepted = function.acceptedCalls.get();
        int mediatedAttempts = function.attemptedReturns.size();
        FunctionValidationException returnFailure = assertThrows(FunctionValidationException.class,
                () -> invoker.invoke(Fixtures.FUNCTION, validInput));
        Fixtures.assertDiagnostic(returnFailure.getMessage(), "pay/v1", null, "{");
        assertTrue(Fixtures.hasCause(returnFailure, jakarta.json.stream.JsonParsingException.class));
        assertEquals(returnBefore, Fixtures.pairs(validInput));
        assertEquals(expected, function.observedArguments.getLast());
        assertEquals(1, function.entries.get() - mediatedEntries);
        assertEquals(1, function.acceptedCalls.get() - mediatedAccepted);
        assertEquals(1, function.attemptedReturns.size() - mediatedAttempts);
        assertEquals("{", function.attemptedReturns.getLast().value());

        function.result = ignored -> "true";
        Fixtures.assertSuccess(invoker, function, validInput, expected, "true");
    }

}
