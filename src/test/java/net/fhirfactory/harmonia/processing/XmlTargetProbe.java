package net.fhirfactory.harmonia.processing;

import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.net.URLStreamHandlerFactory;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Isolated-JVM XML interception probe for the framework's actual input and return validation routes. */
public final class XmlTargetProbe {

    private static final Map<String, AtomicInteger> ACCESS_COUNTS = new ConcurrentHashMap<>();
    private static final String CALIBRATION_TARGET = "http://pf.invalid/calibration";

    private XmlTargetProbe() {
    }

    /** Installs a refusing handler before parser calibration and runs the requested XML document matrix. */
    public static void main(String[] args) throws Exception {
        URL.setURLStreamHandlerFactory(new RefusingHandlerFactory());
        calibratePermissiveParser();
        requireCount(CALIBRATION_TARGET, 1, "permissive parser calibration");
        if (args.length != 1) {
            throw new IllegalArgumentException("Expected one matrix name: input-dtd, input-hints, or output");
        }
        switch (args[0]) {
            case "input-dtd" -> inputDtdMatrix();
            case "input-hints" -> inputHintsMatrix();
            case "output" -> outputMatrix();
            default -> throw new IllegalArgumentException("Unknown XML matrix: " + args[0]);
        }
        System.out.println("parser_calibration=observed");
        System.out.println("xml_matrix=" + args[0] + ":passed");
    }

    /** Runs the complete input DTD/entity set and its successful plain-root control. */
    private static void inputDtdMatrix() throws Exception {
        List<DocumentCase> cases = List.of(
                new DocumentCase("bare-doctype", "<!DOCTYPE r><r/>", null, true),
                new DocumentCase("external-dtd", "<!DOCTYPE r SYSTEM \"http://pf.invalid/d\"><r/>",
                        "http://pf.invalid/d", true),
                new DocumentCase("internal-only-dtd", "<!DOCTYPE r [<!ENTITY x \"ok\">]><r/>", null, true),
                new DocumentCase("external-general-entity",
                        "<!DOCTYPE r [<!ENTITY x SYSTEM \"http://pf.invalid/e\">]><r>&x;</r>",
                        "http://pf.invalid/e", true),
                new DocumentCase("external-parameter-entity",
                        "<!DOCTYPE r [<!ENTITY % p SYSTEM \"http://pf.invalid/p\">%p;]><r/>",
                        "http://pf.invalid/p", true));
        for (DocumentCase document : cases) {
            inputTrial(document);
        }
        inputTrial(new DocumentCase("plain-root", "<r/>", null, false));
    }

    /** Runs accepted XInclude and schema-hint documents with per-target controls. */
    private static void inputHintsMatrix() throws Exception {
        inputTrial(new DocumentCase("xinclude-hint",
                "<r xmlns:xi=\"http://www.w3.org/2001/XInclude\"><xi:include href=\"http://pf.invalid/i\"/></r>",
                "http://pf.invalid/i", false));
        inputTrial(new DocumentCase("schema-hint",
                "<r xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" "
                        + "xsi:noNamespaceSchemaLocation=\"http://pf.invalid/s\"/>",
                "http://pf.invalid/s", false));
    }

    /** Runs every DTD, hint and plain-root return case through post-execution validation. */
    private static void outputMatrix() throws Exception {
        for (DocumentCase document : List.of(
                new DocumentCase("bare-doctype", "<!DOCTYPE r><r/>", null, true),
                new DocumentCase("external-dtd", "<!DOCTYPE r SYSTEM \"http://pf.invalid/d\"><r/>",
                        "http://pf.invalid/d", true),
                new DocumentCase("internal-only-dtd", "<!DOCTYPE r [<!ENTITY x \"ok\">]><r/>", null, true),
                new DocumentCase("external-general-entity",
                        "<!DOCTYPE r [<!ENTITY x SYSTEM \"http://pf.invalid/e\">]><r>&x;</r>",
                        "http://pf.invalid/e", true),
                new DocumentCase("external-parameter-entity",
                        "<!DOCTYPE r [<!ENTITY % p SYSTEM \"http://pf.invalid/p\">%p;]><r/>",
                        "http://pf.invalid/p", true),
                new DocumentCase("xinclude-hint",
                        "<r xmlns:xi=\"http://www.w3.org/2001/XInclude\"><xi:include href=\"http://pf.invalid/i\"/></r>",
                        "http://pf.invalid/i", false),
                new DocumentCase("schema-hint",
                        "<r xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" "
                                + "xsi:noNamespaceSchemaLocation=\"http://pf.invalid/s\"/>",
                        "http://pf.invalid/s", false),
                new DocumentCase("plain-root", "<r/>", null, false))) {
            outputTrial(document);
        }
    }

    /** Executes one actual input-validation trial and independently records PRE or successful entry. */
    private static void inputTrial(DocumentCase document) throws Exception {
        ProbeFunction function = new ProbeFunction(SerialisationFormat.XML, SerialisationFormat.JSON, "true");
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        registry.register(function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
        var topic = function.definition.functionName();
        require(registry.resolve(topic) == function && function.entries.get() == 0, document.label() + " registration");
        var caller = new LinkedHashMap<>(Map.of(0, document.text()));
        var image = pairs(caller);
        int before = controlBefore(document.target());
        FunctionValidationException failure = null;
        String actual = null;
        try {
            actual = invoker.invoke(topic, caller);
        } catch (FunctionValidationException expected) {
            failure = expected;
        } finally {
            controlAfter(document.target(), before, document.label() + " input");
        }
        require(image.equals(pairs(caller)), document.label() + " caller changed");
        if (document.rejected()) {
            require(failure != null, document.label() + " input unexpectedly passed validation");
            require(failure.getMessage().contains("pay/v1") && failure.getMessage().contains("position 0"),
                    document.label() + " input diagnostic context mismatch");
            require(!failure.getMessage().contains(document.text()), document.label() + " document leaked");
            require(hasCause(failure, org.xml.sax.SAXParseException.class),
                    document.label() + " input did not retain the XML parser cause");
            require(registry.resolve(topic) == function, document.label() + " wrong binding");
            require(function.entries.get() == 0, document.label() + " input did not fail before execute");
            require(function.acceptedCalls.get() == 0, document.label() + " input was accepted");
            require(function.attempts.isEmpty(), document.label() + " input attempted a return");
            recover(invoker, function, "<r/>", "true", document.label());
        } else {
            require(failure == null, document.label() + " input failed: " + failure);
            require("true".equals(actual), document.label() + " input result changed");
            require(function.entries.get() == 1 && function.acceptedCalls.get() == 1,
                    document.label() + " input did not enter exactly once");
            require(function.arguments.equals(List.of(image)), document.label() + " input was not observed exactly");
            require(function.attempts.equals(List.of("true")), document.label() + " input return attempt mismatch");
        }
        System.out.println("input_case=" + document.label() + ":" + (failure == null ? "accepted" : "PRE"));
    }

    /** Executes one actual return-validation trial and independently records POST or exact success. */
    private static void outputTrial(DocumentCase document) throws Exception {
        ProbeFunction function = new ProbeFunction(SerialisationFormat.JSON, SerialisationFormat.XML, document.text());
        InMemoryProcessingFunctionRegistry registry = new InMemoryProcessingFunctionRegistry();
        registry.register(function);
        DefaultProcessingFunctionInvoker invoker = new DefaultProcessingFunctionInvoker(registry);
        var topic = function.definition.functionName();
        require(registry.resolve(topic) == function && function.entries.get() == 0, document.label() + " registration");
        var caller = new LinkedHashMap<>(Map.of(0, "7"));
        var image = pairs(caller);
        int before = controlBefore(document.target());
        FunctionValidationException failure = null;
        String actual = null;
        try {
            actual = invoker.invoke(topic, caller);
        } catch (FunctionValidationException expected) {
            failure = expected;
        } finally {
            controlAfter(document.target(), before, document.label() + " output");
        }
        require(image.equals(pairs(caller)), document.label() + " caller changed");
        if (document.rejected()) {
            require(failure != null, document.label() + " output unexpectedly passed validation");
            require(failure.getMessage().contains("pay/v1") && failure.getMessage().contains("position") == false,
                    document.label() + " output diagnostic context mismatch");
            require(!failure.getMessage().contains(document.text()), document.label() + " document leaked");
            require(hasCause(failure, org.xml.sax.SAXParseException.class),
                    document.label() + " output did not retain the XML parser cause");
            require(function.entries.get() == 1 && function.acceptedCalls.get() == 1,
                    document.label() + " output did not fail after one accepted execution");
            require(function.arguments.equals(List.of(image)), document.label() + " output input was not recorded");
            require(function.attempts.equals(List.of(document.text())), document.label() + " output attempt mismatch");
            function.result = "<r/>";
            recover(invoker, function, "7", "<r/>", document.label());
        } else {
            require(failure == null, document.label() + " output failed: " + failure);
            require(document.text().equals(actual), document.label() + " output spelling changed");
            require(function.entries.get() == 1 && function.acceptedCalls.get() == 1,
                    document.label() + " output did not enter exactly once");
            require(function.arguments.equals(List.of(image)), document.label() + " output input was not recorded");
            require(function.attempts.equals(List.of(document.text())), document.label() + " output attempt mismatch");
        }
        System.out.println("output_case=" + document.label() + ":" + (failure == null ? "accepted" : "POST"));
    }


    /** Copies every pair in encounter order without retaining caller-backed entries. */
    private static List<Map.Entry<Integer, String>> pairs(Map<Integer, String> values) {
        return values.entrySet().stream().map(Map.Entry::copyOf).toList();
    }

    /** Checks one plain-root success on the same route after a rejected document. */
    private static void recover(ProcessingFunctionInvoker invoker, ProbeFunction function,
                                String input, String expected, String label) {
        var caller = new LinkedHashMap<>(Map.of(0, input));
        var image = pairs(caller);
        int entries = function.entries.get();
        int accepted = function.acceptedCalls.get();
        int attempts = function.attempts.size();
        String result = invoker.invoke(function.definition.functionName(), caller);
        require(expected.equals(result) && image.equals(pairs(caller)), label + " recovery result or caller");
        require(function.entries.get() == entries + 1 && function.acceptedCalls.get() == accepted + 1,
                label + " recovery entry or acceptance");
        require(function.arguments.getLast().equals(image), label + " recovery arguments");
        require(function.attempts.size() == attempts + 1 && function.attempts.getLast().equals(expected),
                label + " recovery attempt");
    }

    /** Establishes a refusing positive control for the exact external URL immediately before validation. */
    private static int controlBefore(String target) throws Exception {
        if (target == null) {
            return 0;
        }
        int prior = count(target);
        refuseExactTarget(target);
        requireCount(target, prior + 1, "pre-validation positive control for " + target);
        return count(target);
    }

    /** Proves zero intervening opens before establishing the same exact-target control after validation. */
    private static void controlAfter(String target, int before, String label) throws Exception {
        if (target == null) {
            return;
        }
        requireCount(target, before, label + " intervening validation");
        refuseExactTarget(target);
        requireCount(target, before + 1, "post-validation positive control for " + target);
    }

    /** Attempts URL opening through the local handler and requires its IOException refusal. */
    private static void refuseExactTarget(String target) throws Exception {
        try {
            URI.create(target).toURL().openConnection();
            throw new AssertionError("Refusing HTTP handler unexpectedly returned a connection for " + target);
        } catch (IOException expected) {
            // The local handler counts and refuses this attempt before any network access.
        }
    }

    /** Calibrates the installed URL interception using a deliberately permissive external-DTD parser. */
    private static void calibratePermissiveParser() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newDefaultInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", true);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", true);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "http");
        String xml = "<!DOCTYPE r SYSTEM \"" + CALIBRATION_TARGET + "\"><r/>";
        try {
            factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
        } catch (Exception expected) {
            // The calibrated handler refuses the parser's external-DTD request locally.
        }
    }

    /** Returns the current observation count for one exact external target. */
    private static int count(String target) {
        AtomicInteger count = ACCESS_COUNTS.get(target);
        return count == null ? 0 : count.get();
    }

    /** Fails a matrix trial when its target-specific event count differs from expectation. */
    private static void requireCount(String target, int expected, String description) {
        if (target == null) {
            require(expected == 0, description + " has no external target but expected observations");
            return;
        }
        require(count(target) == expected, description + " expected " + expected + " observations but saw " + count(target));
    }

    /** Raises an assertion failure in the child so the parent sees a nonzero process outcome. */
    private static void require(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError(description);
        }
    }

    /** Searches the preserved chain for the public parser failure type. */
    private static boolean hasCause(Throwable failure, Class<? extends Throwable> expected) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (expected.isInstance(cause)) {
                return true;
            }
        }
        return false;
    }

    /** One exact document, optional external URL and expected validation phase. */
    private record DocumentCase(String label, String text, String target, boolean rejected) {
    }

    /** Test-only function with entry, accepted-input and return-attempt observations independent of the invoker. */
    private static final class ProbeFunction implements ProcessingFunction {
        private final ProcessingFunctionDefinition definition;
        private String result;
        private final AtomicInteger entries = new AtomicInteger();
        private final AtomicInteger acceptedCalls = new AtomicInteger();
        private final List<List<Map.Entry<Integer, String>>> arguments = new ArrayList<>();
        private final List<String> attempts = new ArrayList<>();

        /** Constructs the default function contract with only the declared formats and result changed. */
        private ProbeFunction(SerialisationFormat inputFormat, SerialisationFormat outputFormat, String result) {
            FunctionParameter parameter = new FunctionParameter("amount", new Topic("Money"),
                    new Topic("AmountShape"), inputFormat, true);
            FunctionReturn returnDefinition = new FunctionReturn(new Topic("decision"),
                    new Topic("DecisionShape"), outputFormat);
            definition = new ProcessingFunctionDefinition(new Topic("pay/v1"), "Pay invoice",
                    Map.of(0, parameter), returnDefinition);
            this.result = result;
        }

        /** Supplies the metadata selected for this registration trial. */
        @Override
        public ProcessingFunctionDefinition getFunctionDefinition() {
            return definition;
        }

        /** Counts entry before inspecting arguments or producing a result. */
        @Override
        public String execute(Map<Integer, String> parameterSet) {
            entries.incrementAndGet();
            arguments.add(pairs(parameterSet));
            require(parameterSet.size() == 1 && parameterSet.containsKey(0), "expected only position zero");
            acceptedCalls.incrementAndGet();
            attempts.add(result);
            return result;
        }
    }

    /** Installs an HTTP handler that counts exact targets and refuses before any network access. */
    private static final class RefusingHandlerFactory implements URLStreamHandlerFactory {
        @Override
        public URLStreamHandler createURLStreamHandler(String protocol) {
            if (!"http".equals(protocol)) {
                return null;
            }
            return new URLStreamHandler() {
                @Override
                protected URLConnection openConnection(URL url) throws IOException {
                    ACCESS_COUNTS.computeIfAbsent(url.toExternalForm(), ignored -> new AtomicInteger())
                            .incrementAndGet();
                    throw new IOException("Local XML probe refuses external access");
                }
            };
        }
    }
}
