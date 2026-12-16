package net.fhirfactory.harmonia.processing;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Resolves and validates each call using an independent immutable parameter snapshot. Direct calls to
 * {@link ProcessingFunction#execute(Map)} bypass these checks; the caller must prevent concurrent mutation while a
 * supplied map is being copied.
 */
public final class DefaultProcessingFunctionInvoker implements ProcessingFunctionInvoker {

    /** Registry supplying the exact executable and retained contract for each call. */
    private final ProcessingFunctionRegistry registry;

    /** Creates an invoker backed by the supplied registry. */
    public DefaultProcessingFunctionInvoker(ProcessingFunctionRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    /** {@inheritDoc} */
    @Override
    public String invoke(Topic functionName, Map<Integer, String> parameterSet) {
        ProcessingFunction function = registry.resolve(functionName);
        ProcessingFunctionDefinition definition = registry.getDefinition(functionName);
        if (parameterSet == null) {
            throw validation(functionName, "parameter map is absent", null);
        }

        Map<Integer, String> snapshot = snapshot(functionName, parameterSet);
        validateContract(functionName, definition, snapshot);
        for (Map.Entry<Integer, String> parameter : snapshot.entrySet()) {
            FunctionParameter contract = definition.parameters().get(parameter.getKey());
            try {
                RepresentationValidator.validate(parameter.getValue(), contract.serialisationFormat());
            } catch (RuntimeException exception) {
                throw validation(functionName, "parameter position " + parameter.getKey()
                        + " has an invalid " + contract.serialisationFormat() + " representation", exception);
            }
        }

        String result;
        try {
            result = function.execute(snapshot);
        } catch (FunctionExecutionException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new FunctionExecutionException("Function '" + functionName.value() + "' execution failed", exception);
        }

        if (result == null) {
            throw validation(functionName, "return value is absent", null);
        }
        try {
            RepresentationValidator.validate(result, definition.returnDefinition().serialisationFormat());
        } catch (RuntimeException exception) {
            throw validation(functionName, "return value has an invalid "
                    + definition.returnDefinition().serialisationFormat() + " representation", exception);
        }
        return result;
    }

    /** Copies each encountered argument into a private naturally ordered map and exposes only an immutable view. */
    private Map<Integer, String> snapshot(Topic functionName, Map<Integer, String> supplied) {
        TreeMap<Integer, String> copy = new TreeMap<>();
        try {
            for (Map.Entry<Integer, String> entry : supplied.entrySet()) {
                Integer position = entry.getKey();
                String value = entry.getValue();
                if (position == null || value == null) {
                    throw validation(functionName, "parameter position " + position + " has a null key or value", null);
                }
                copy.put(position, value);
            }
        } catch (FunctionValidationException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw validation(functionName, "parameter map contains an invalid entry", exception);
        }
        return Collections.unmodifiableSortedMap(copy);
    }

    /** Enforces declared keys and mandatory positions before representation parsing or function entry. */
    private void validateContract(Topic functionName, ProcessingFunctionDefinition definition,
                                  Map<Integer, String> snapshot) {
        for (Integer position : snapshot.keySet()) {
            if (!definition.parameters().containsKey(position)) {
                throw validation(functionName, "parameter position " + position + " is not declared", null);
            }
        }
        for (Map.Entry<Integer, FunctionParameter> parameter : definition.parameters().entrySet()) {
            if (parameter.getValue().mandatory() && !snapshot.containsKey(parameter.getKey())) {
                throw validation(functionName, "required parameter position " + parameter.getKey() + " is missing", null);
            }
        }
    }

    /** Creates a payload-free validation diagnostic while retaining an optional parser or copying cause. */
    private FunctionValidationException validation(Topic functionName, String detail, Throwable cause) {
        String diagnostic = "Function '" + functionName.value() + "': " + detail;
        return cause == null ? new FunctionValidationException(diagnostic)
                : new FunctionValidationException(diagnostic, cause);
    }
}