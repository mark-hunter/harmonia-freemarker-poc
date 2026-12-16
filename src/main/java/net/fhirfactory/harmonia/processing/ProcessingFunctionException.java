package net.fhirfactory.harmonia.processing;

/** Base unchecked exception for processing-function resolution, validation and execution failures. */
public class ProcessingFunctionException extends RuntimeException {

    /** Creates a framework failure with a diagnostic message. */
    public ProcessingFunctionException(String message) {
        super(message);
    }

    /** Creates a framework failure with a diagnostic message and original cause. */
    public ProcessingFunctionException(String message, Throwable cause) {
        super(message, cause);
    }
}