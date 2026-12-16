package net.fhirfactory.harmonia.processing;

/** Immutable description of one positional processing-function input. */
public record FunctionParameter(
        /** Exact unique name used to identify this parameter within one definition. */
        String parameterName,
        /** Topic describing the information conveyed by the parameter. */
        Topic parameterConcept,
        /** Topic identifying the parameter's information structure. */
        Topic parameterStructure,
        /** Syntax that the supplied string must satisfy. */
        SerialisationFormat serialisationFormat,
        /** Whether callers must supply this positional value. */
        boolean mandatory) {

    /** Validates every descriptive field while preserving accepted text exactly. */
    public FunctionParameter {
        if (parameterName == null || parameterName.isBlank()) {
            throw new IllegalArgumentException("Parameter name must be nonblank");
        }
        if (parameterConcept == null || parameterStructure == null || serialisationFormat == null) {
            throw new IllegalArgumentException("Parameter concepts, structure and format are required");
        }
    }
}