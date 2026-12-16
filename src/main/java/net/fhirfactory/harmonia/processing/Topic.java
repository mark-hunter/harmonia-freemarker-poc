package net.fhirfactory.harmonia.processing;

/** An exact, immutable identifier for a processing function or information concept. */
public record Topic(
        /** The exact identifier text; leading and trailing nonblank characters are preserved. */
        String value) {

    /** Rejects a missing or blank value without changing accepted identity text. */
    public Topic(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Topic value must be nonblank");
        }
        this.value = value;
    }
}