package net.fhirfactory.harmonia.processing;

/** Indicates that an exact processing-function identity is not registered. */
public class FunctionResolutionException extends ProcessingFunctionException {

    /** Creates a resolution failure. */
    public FunctionResolutionException(String message) {
        super(message);
    }

    /** Creates a resolution failure with its underlying cause. */
    public FunctionResolutionException(String message, Throwable cause) {
        super(message, cause);
    }
}