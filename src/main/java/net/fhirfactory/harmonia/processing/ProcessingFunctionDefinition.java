package net.fhirfactory.harmonia.processing;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Immutable metadata contract for a processing function. */
public record ProcessingFunctionDefinition(
        /** Exact function identity used for registration and resolution. */
        Topic functionName,
        /** Human-readable description, retained without normalisation. */
        String description,
        /** Immutable sparse mapping from nonnegative positions to parameter contracts. */
        Map<Integer, FunctionParameter> parameters,
        /** Required contract for the execution result. */
        FunctionReturn returnDefinition) {

    /** Validates the definition and stores an independent ascending, unmodifiable parameter map. */
    public ProcessingFunctionDefinition {
        if (functionName == null || description == null || description.isBlank()
                || parameters == null || returnDefinition == null) {
            throw new IllegalArgumentException("Function name, description, parameters and return are required");
        }

        TreeMap<Integer, FunctionParameter> copy = new TreeMap<>();
        Set<String> names = new HashSet<>();
        try {
            for (Map.Entry<Integer, FunctionParameter> entry : parameters.entrySet()) {
                Integer position = entry.getKey();
                FunctionParameter parameter = entry.getValue();
                if (position == null || position < 0 || parameter == null) {
                    throw new IllegalArgumentException("Parameter positions must be nonnegative with non-null definitions");
                }
                if (!names.add(parameter.parameterName())) {
                    throw new IllegalArgumentException("Parameter names must be unique");
                }
                copy.put(position, parameter);
            }
        } catch (ClassCastException exception) {
            throw new IllegalArgumentException("Parameter map contains an invalid key or definition", exception);
        }
        parameters = Collections.unmodifiableMap(copy);
    }
}