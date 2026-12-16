package net.fhirfactory.harmonia.processing;

/** Compatibility entry point delegating to the complete isolated XML target probe. */
public final class XmlInterceptionProbe {

    private XmlInterceptionProbe() {
    }

    /** Delegates to the vector-specific child probe rather than maintaining a second parser experiment. */
    public static void main(String[] args) throws Exception {
        XmlTargetProbe.main(args);
    }
}