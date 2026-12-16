package net.fhirfactory.harmonia.processing;

import java.util.Map;

/** Resolves and validates a processing-function call before returning its validated result. */
public interface ProcessingFunctionInvoker {

    /**
     * Invokes the exact function with serialised positional inputs, validating the retained contract and result.
     *
     * @param functionName exact registered function identity
     * @param parameterSet caller-owned sparse map of positional serialised values
     * @return the original validated serialised result
     * @throws FunctionResolutionException if the function is not registered
     * @throws FunctionValidationException if inputs or the returned representation violate the contract
     * @throws FunctionExecutionException if execution throws a runtime exception
     */
    String invoke(Topic functionName, Map<Integer, String> parameterSet);
}