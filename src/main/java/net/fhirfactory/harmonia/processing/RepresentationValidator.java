package net.fhirfactory.harmonia.processing;

import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.stream.JsonParser;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.StringReader;

/** Package-private syntax validation so parser types remain outside the public function API. */
final class RepresentationValidator {

    /** Shared immutable factory; each validation obtains its own parser and traversal state. */
    private static final jakarta.json.stream.JsonParserFactory JSON_PARSERS = Json.createParserFactory(java.util.Map.of());
    /** JAXP feature identifiers used to fail closed on parser configurations lacking required controls. */
    private static final String DISALLOW_DOCTYPE = "http://apache.org/xml/features/disallow-doctype-decl";
    private static final String EXTERNAL_GENERAL = "http://xml.org/sax/features/external-general-entities";
    private static final String EXTERNAL_PARAMETER = "http://xml.org/sax/features/external-parameter-entities";
    private static final String LOAD_EXTERNAL_DTD = "http://apache.org/xml/features/nonvalidating/load-external-dtd";

    private RepresentationValidator() {
    }

    /** Validates one complete representation without normalising or returning rewritten text. */
    static void validate(String text, SerialisationFormat format) {
        if (text == null) {
            throw new IllegalArgumentException("Representation is null");
        }
        if (format == SerialisationFormat.JSON) {
            validateJson(text);
        } else {
            validateXml(text);
        }
    }

    /** Requires exactly one complete JSON value and consumes parser input through exhaustion. */
    private static void validateJson(String text) {
        try (JsonParser parser = JSON_PARSERS.createParser(new StringReader(text))) {
            boolean started = false;
            boolean complete = false;
            int depth = 0;
            while (parser.hasNext()) {
                JsonParser.Event event = parser.next();
                if (complete) {
                    throw new IllegalArgumentException("More than one JSON root value");
                }
                if (!started) {
                    started = true;
                    if (event == JsonParser.Event.START_OBJECT || event == JsonParser.Event.START_ARRAY) {
                        depth = 1;
                    } else if (isScalar(event)) {
                        complete = true;
                    } else {
                        throw new IllegalArgumentException("JSON root must be a value");
                    }
                } else if (event == JsonParser.Event.START_OBJECT || event == JsonParser.Event.START_ARRAY) {
                    depth++;
                } else if (event == JsonParser.Event.END_OBJECT || event == JsonParser.Event.END_ARRAY) {
                    depth--;
                    if (depth == 0) {
                        complete = true;
                    }
                }
            }
            if (!started || !complete) {
                throw new IllegalArgumentException("JSON text is incomplete");
            }
        } catch (JsonException exception) {
            throw new IllegalArgumentException("Invalid JSON text", exception);
        }
    }

    /** Identifies JSON events that complete a root without container delimiters. */
    private static boolean isScalar(JsonParser.Event event) {
        return event == JsonParser.Event.VALUE_STRING || event == JsonParser.Event.VALUE_NUMBER
                || event == JsonParser.Event.VALUE_TRUE || event == JsonParser.Event.VALUE_FALSE
                || event == JsonParser.Event.VALUE_NULL;
    }

    /** Parses one namespace-aware XML document with external access and every DOCTYPE prohibited. */
    private static void validateXml(String text) {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newDefaultInstance();
        try {
            factory.setNamespaceAware(true);
            factory.setValidating(false);
            factory.setXIncludeAware(false);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            factory.setFeature(EXTERNAL_GENERAL, false);
            factory.setFeature(EXTERNAL_PARAMETER, false);
            factory.setFeature(LOAD_EXTERNAL_DTD, false);
            factory.setFeature(DISALLOW_DOCTYPE, true);
        } catch (ParserConfigurationException | IllegalArgumentException exception) {
            throw new IllegalStateException("Required XML security controls are unavailable", exception);
        }
        try {
            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.setEntityResolver((publicId, systemId) -> {
                throw new SAXException("External entity resolution is prohibited");
            });
            builder.setErrorHandler(new ErrorHandler() {
                @Override
                public void warning(SAXParseException exception) throws SAXException {
                    throw exception;
                }

                @Override
                public void error(SAXParseException exception) throws SAXException {
                    throw exception;
                }

                @Override
                public void fatalError(SAXParseException exception) throws SAXException {
                    throw exception;
                }
            });
            builder.parse(new InputSource(new StringReader(text)));
        } catch (ParserConfigurationException exception) {
            throw new IllegalStateException("Required XML parser configuration is unavailable", exception);
        } catch (SAXException | IOException exception) {
            throw new IllegalArgumentException("Invalid XML document", exception);
        }
    }

}