package net.fhirfactory.harmonia.processing;

/** Immutable description of a processing function's required serialised result. */
public record FunctionReturn(
        /** Topic describing the result's information meaning. */
        Topic returnConcept,
        /** Topic identifying the result's information structure. */
        Topic returnStructure,
        /** Syntax that the returned string must satisfy. */
        SerialisationFormat serialisationFormat) {

    /** Requires meaning, structure and representation for every returned value. */
    public FunctionReturn {
        if (returnConcept == null || returnStructure == null || serialisationFormat == null) {
            throw new IllegalArgumentException("Return concepts, structure and format are required");
        }
    }
}