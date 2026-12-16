package net.fhirfactory.harmonia.processing;

import java.util.Set;

/** Registers processing functions and exposes their exact identity and retained metadata. */
public interface ProcessingFunctionRegistry {

    /**
     * Validates and publishes a function; duplicate identities are rejected without replacing the existing entry.
     *
     * @param function executable function with a matching, valid definition
     * @throws FunctionValidationException if registration is invalid or its identity is already present
     */
    void register(ProcessingFunction function);

    /**
     * Resolves an exact function identity without version or prefix fallback.
     *
     * @param functionName exact function identity
     * @return the registered executable
     * @throws FunctionResolutionException if the identity is null or unknown
     */
    ProcessingFunction resolve(Topic functionName);

    /**
     * Returns the immutable definition retained when the function was registered.
     *
     * @param functionName exact registered identity
     * @return the retained metadata contract
     * @throws FunctionResolutionException if the identity is null or unknown
     */
    ProcessingFunctionDefinition getDefinition(Topic functionName);

    /**
     * Returns an immutable point-in-time set of registered function identities.
     *
     * @return immutable identity snapshot
     */
    Set<Topic> getRegisteredFunctionNames();
}