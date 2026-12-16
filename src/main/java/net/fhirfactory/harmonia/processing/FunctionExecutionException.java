package net.fhirfactory.harmonia.processing;

/** Indicates a runtime failure originating while a processing function executes. */
public class FunctionExecutionException extends ProcessingFunctionException {

    /** Creates an execution failure. */
    public FunctionExecutionException(String message) {
        super(message);
    }

    /** Creates an execution failure with its original cause. */
    public FunctionExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}