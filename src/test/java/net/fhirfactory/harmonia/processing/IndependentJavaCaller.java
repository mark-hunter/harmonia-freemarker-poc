package net.fhirfactory.harmonia.processing;

import jakarta.json.spi.JsonProvider;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/** Child entry point proving native invocation works without FreeMarker or CDI libraries. */
public final class IndependentJavaCaller {

    private IndependentJavaCaller() {
    }

    /** Runs exact direct and mediated default calls and reports their independent observations. */
    public static void main(String[] args) throws Exception {
        boolean freemarkerAbsent = absent("freemarker.template.Configuration");
        boolean cdiAbsent = absent("jakarta.enterprise.inject.spi.CDI");
        String provider = JsonProvider.provider().getClass().getName();
        FunctionParameter parameter = new FunctionParameter("amount", new Topic("Money"),
                new Topic("AmountShape"), SerialisationFormat.JSON, true);
        FunctionReturn returnDefinition = new FunctionReturn(new Topic("decision"), new Topic("DecisionShape"),
                SerialisationFormat.JSON);
        ProcessingFunctionDefinition definition = new ProcessingFunctionDefinition(new Topic("pay/v1"),
                "Pay invoice", Map.of(0, parameter), returnDefinition);
        AtomicInteger entries = new AtomicInteger();
        var expected = List.of(Map.entry(0, "7"));
        List<List<Map.Entry<Integer, String>>> arguments = new ArrayList<>();
        AtomicInteger accepted = new AtomicInteger();
        List<String> attempts = new ArrayList<>();
        ProcessingFunction function = new ProcessingFunction() {
            /** Supplies the metadata selected for this registration trial. */
            @Override
            public ProcessingFunctionDefinition getFunctionDefinition() {
                return definition;
            }

            /** Counts entry before inspecting arguments or producing a result. */
            @Override
            public String execute(Map<Integer, String> parameterSet) {
                entries.incrementAndGet();
                var observed = pairs(parameterSet);
                arguments.add(observed);
                if (!expected.equals(observed)) {
                    throw new AssertionError("Unexpected arguments " + observed);
                }
                accepted.incrementAndGet();
                attempts.add("true");
                return "true";
            }
        };

        Map<Integer, String> directInput = new LinkedHashMap<>();
        directInput.put(0, "7");
        var directBefore = pairs(directInput);
        String directResult = function.execute(directInput);
        if (entries.get() != 1 || accepted.get() != 1 || !arguments.equals(List.of(expected))
                || !directBefore.equals(pairs(directInput)) || !attempts.equals(List.of("true"))
                || !"true".equals(directResult)) {
            throw new AssertionError("Direct call observations differ from F");
        }
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        registry.register(function);
        if (registry.resolve(definition.functionName()) != function || entries.get() != 1) {
            throw new AssertionError("Registration executed or replaced the direct function");
        }
        Map<Integer, String> mediatedInput = new LinkedHashMap<>();
        mediatedInput.put(0, "7");
        var mediatedBefore = pairs(mediatedInput);
        String mediatedResult = new DefaultProcessingFunctionInvoker(registry)
                .invoke(new Topic("pay/v1"), mediatedInput);
        if (entries.get() != 2 || accepted.get() != 2 || !arguments.equals(List.of(expected, expected))
                || !mediatedBefore.equals(pairs(mediatedInput)) || !attempts.equals(List.of("true", "true"))
                || !"true".equals(mediatedResult)) {
            throw new AssertionError("Mediated call observations differ from F");
        }
        System.out.println("freemarker_absent=" + freemarkerAbsent);
        System.out.println("cdi_absent=" + cdiAbsent);
        System.out.println("json_provider=" + provider);
        System.out.println("direct_input=" + arguments.getFirst());
        System.out.println("direct_result=" + directResult);
        System.out.println("mediated_input=" + arguments.getLast());
        System.out.println("mediated_result=" + mediatedResult);
        System.out.println("accepted_count=" + accepted.get());
        System.out.println("entry_count=" + entries.get());
    }

    /** Detaches all entries in their original traversal order for path-specific comparisons. */
    private static List<Map.Entry<Integer, String>> pairs(Map<Integer, String> values) {
        return values.entrySet().stream().map(Map.Entry::copyOf).toList();
    }

    /** Reports whether an excluded dependency class cannot be loaded by this isolated application classpath. */
    private static boolean absent(String className) {
        try {
            Class.forName(className);
            return false;
        } catch (ClassNotFoundException expected) {
            return true;
        }
    }
}
