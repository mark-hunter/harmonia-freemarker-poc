package net.fhirfactory.harmonia.processing;

/** Indicates invalid function metadata, invocation arguments or returned representation. */
public class FunctionValidationException extends ProcessingFunctionException {

    /** Creates a validation failure. */
    public FunctionValidationException(String message) {
        super(message);
    }

    /** Creates a validation failure with its underlying cause. */
    public FunctionValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}