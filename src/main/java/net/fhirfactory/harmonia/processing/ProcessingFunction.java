package net.fhirfactory.harmonia.processing;

import java.util.Map;

/** A directly callable Java capability with a declared serialised information contract. */
public interface ProcessingFunction {

    /** Returns the immutable metadata supplied by this implementation. */
    ProcessingFunctionDefinition getFunctionDefinition();

    /** Returns this function's identity, derived from its definition by default. */
    default Topic getFunctionName() {
        return getFunctionDefinition().functionName();
    }

    /**
     * Executes once with an ordered, immutable parameter snapshot when called through the invoker.
     * Direct callers own validation and argument-map safety; runtime exceptions are classified by the invoker.
     *
     * @param parameterSet positional serialised input values
     * @return the serialised result; null is rejected by the invoker
     */
    String execute(Map<Integer, String> parameterSet);
}