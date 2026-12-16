package net.fhirfactory.harmonia.processing;

/** The supported serialised representations for function parameters and returns. */
public enum SerialisationFormat {
    /** JSON text as defined by Jakarta JSON Processing. */
    JSON,
    /** One well-formed XML document as defined by the JDK XML parser. */
    XML
}