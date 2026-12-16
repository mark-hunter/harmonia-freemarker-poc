# Increment 002 — ProcessingFunction Foundation

**On 16 December 2026, Mark Hunter, Solution Architect, accepted this design, decisions D1–D6, the technology selections and dependency versions, and the [Test Plan](../test-plans/002-processing-function-foundation.md).** Implementation requires separate Solution Architect authorisation.

[Increment 001](../test-reports/001-freemarker-fundamentals-review.md) demonstrated Java effects and result-dependent processing through interpreter callbacks. The [processing concept](processing-concept.md) needs a capability Java can use independently. This increment establishes that boundary without a template, container or Harmonia runtime.

## Public contract

Conceptual signatures omit constructor checks. Each public type stands alone. Map and Set are Java collections.

```java
public record Topic(String value) {}

public enum SerialisationFormat { JSON, XML }

public record FunctionParameter(
    String parameterName,
    Topic parameterConcept,
    Topic parameterStructure,
    SerialisationFormat serialisationFormat,
    boolean mandatory
) {}

public record FunctionReturn(
    Topic returnConcept,
    Topic returnStructure,
    SerialisationFormat serialisationFormat
) {}

public record ProcessingFunctionDefinition(
    Topic functionName,
    String description,
    Map<Integer, FunctionParameter> parameters,
    FunctionReturn returnDefinition
) {}

public interface ProcessingFunction {
    ProcessingFunctionDefinition getFunctionDefinition();

    default Topic getFunctionName() {
        return getFunctionDefinition().functionName();
    }

    String execute(Map<Integer, String> parameterSet);
}

public interface ProcessingFunctionRegistry {
    void register(ProcessingFunction function);
    ProcessingFunction resolve(Topic functionName);
    ProcessingFunctionDefinition getDefinition(Topic functionName);
    Set<Topic> getRegisteredFunctionNames();
}

public interface ProcessingFunctionInvoker {
    String invoke(Topic functionName, Map<Integer, String> parameterSet);
}
```

## Accepted architectural decisions

### D1 — Metadata completeness and construction failures

All metadata must be valid at construction. Every descriptive and semantic field is mandatory. Require non-null, nonblank names and descriptions. Preserve supplied names exactly and compare parameter names within a definition using exact String equality. Invalid metadata construction, including Topic construction, raises IllegalArgumentException.

Topic is an immutable PoC identity. Reject Java null, empty and blank text. Retain all characters of accepted values. String equality and corresponding hashing apply without trimming, case folding, Unicode normalisation, naming conventions, version parsing or HCIM semantics.

The function supplies the authoritative definition. Its default name follows that definition. The definition holds only metadata, with no executable reference. Take a defensive snapshot of positions and immutable parameter records at construction. Neither the original map nor any exposed view can change the definition. Names are unique within a definition. Each position is a stable non-negative zero-based integer identifier. Only invocation requires ordered traversal.

Concept identifies what information means. Structure describes its expected shape. Neither Topic triggers lookup or schema validation. Each parameter fixes its own format and mandatory flag. Every function declares one FunctionReturn with its own format. There is no void or optional result.

### D2 — Parameter position domain and absent maps

Empty and sparse definitions are valid. A Java-null definition map, key or value, or a negative position, raises IllegalArgumentException at construction. The invocation equivalents raise FunctionValidationException. An empty invocation map is valid exactly when there are no mandatory parameters, including when all parameters are optional. An omitted position differs from a present Java-null value and from serialised JSON null.

### D3 — Registration and identity consistency

At registration validate the implementation, its definition and identity, including agreement between any overridden name and the definition Topic. Reject Java null for any of these, inconsistent names and duplicate Topics (even the same instance) with FunctionValidationException. Every rejected registration leaves all bindings, definitions and names unchanged.

Retain the validated immutable definition obtained at registration alongside the executable. Serve that definition on discovery. The function must keep both identity and definition stable throughout its registered lifetime. Resolve by exact Topic. Unknown and Java-null lookup names raise FunctionResolutionException for resolve and getDefinition. Expose immutable point-in-time name sets with unspecified traversal order. Distinct names such as `rate/v1` and `rate/v2` coexist. A query for `rate` has no implicit match. There is no replacement, removal, scanning or CDI discovery.

### D4 — XML document restrictions

Apply namespace-aware parsing to arguments and results. Accept ordinary well-formed XML including namespaces, attributes, CDATA, predefined entities and numeric character references. Preserve the original serialised String. Excluding every DOCTYPE, even an internal-only DTD, is a deliberate architectural restriction. Disable XInclude processing and prohibit external entity resolution and all external resource retrieval. Schema validation is outside scope.

### D5 — Execution exception translation

```text
RuntimeException
└── ProcessingFunctionException
    ├── FunctionResolutionException
    ├── FunctionValidationException
    └── FunctionExecutionException
```

This phase-based policy is accepted for the PoC and subject to reconsideration during Harmonia integration. All four framework types support underlying causes.

| Failure origin | Required outcome |
| --- | --- |
| Unknown function during resolution | FunctionResolutionException |
| Invalid invocation contract or input representation | FunctionValidationException |
| FunctionExecutionException from execute | Propagate the same object unchanged |
| Any other RuntimeException from execute, including nested resolution or validation failures | Wrap in FunctionExecutionException with the original exception as cause |
| Malformed, wrong-format or Java-null return | FunctionValidationException |
| JVM-level Error | Propagate without interception |

Diagnostics identify the relevant function Topic and, where applicable, parameter position. Framework-generated diagnostics must not automatically include supplied or returned payloads. Preserve underlying causes without copying their potentially sensitive messages into framework text. A function originating a FunctionExecutionException supplies its own diagnostic context because the invoker must propagate it unchanged.

Never suppress failures or automatically retry, roll back or compensate. An effect completed before a throw or malformed return may remain visible. One execution per successful invocation gives no cross-request delivery guarantee.

### D6 — Invocation snapshot lifetime and sequence

The caller must prevent concurrent mutation during snapshot construction. The invoker never modifies the caller map. Its snapshot must be independent and remain immutable even when retained after return. A read-only view over caller storage cannot meet this guarantee.

| Step | Invoker action | Observable consequence |
| --- | --- | --- |
| 1 | Resolve the function and obtain its registered contract | Unknown identity stops processing before argument access |
| 2 | Reject an absent map and capture an independent immutable snapshot in ascending numerical key order | Preserve sparse positions and exact strings. Translate invalid entries encountered during copying to FunctionValidationException |
| 3 | Check the snapshot against the invocation contract | All mandatory positions present, only declared positions supplied, no Java-null keys or values |
| 4 | Validate each snapshot string in its declared format | A single bad document prevents entry even if all others are valid |
| 5 | Call execute once with that same validated snapshot | No second copy or reread of caller data. The function owns semantic checks, business decisions and effects |
| 6 | Validate the returned string against the declared return format | Java null or invalid syntax fails after execution |
| 7 | Return the original representation | No parse-and-rewrite, coercion or whitespace changes |

For example, with JSON at 0, optional JSON at 1 and XML at 2, a caller can supply 2 then 0. The function sees 0 then 2. Position 1 stays absent. The four characters `null` satisfy JSON syntax even at a mandatory position. Semantic acceptance belongs to the function. A valid JSON `false` can report a declined request successfully. Processing failures travel as exceptions.

An ordered private copy with an unmodifiable view can preserve iteration order. Java's [Map.copyOf](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Map.html) alone gives no traversal guarantee. Direct Java calls to execute bypass resolution and all invoker guarantees, including input preparation and output checks. The function may still enforce its own rules.

Shared resolution and invocation are examined with completed registrations safely published and functions capable of concurrent execution. Per-call state, including parser state, must stay isolated. This experiment establishes no concurrent registration policy or protection for unsafe function state.

## Technology investigation — 15 December 2026

Maven 3.9.12 reported Ubuntu OpenJDK 25.0.5.1 by default and 21.0.13.1 with JAVA_HOME set to `/usr/lib/jvm/java-21-openjdk-amd64`. Keep release 21 and the existing JUnit Jupiter 5.14.5. No POM changes or executable examples form part of this investigation.

| Accepted explicit pin | Rationale and future dependency scope |
| --- | --- |
| [jakarta.json:jakarta.json-api:2.1.3](https://repo.maven.apache.org/maven2/jakarta/json/jakarta.json-api/2.1.3/jakarta.json-api-2.1.3.pom) | Compile and runtime for main Java sources. [Jakarta JSON Processing 2.1](https://jakarta.ee/specifications/jsonp/2.1/) requires Java SE 11 or higher. [Central metadata](https://repo.maven.apache.org/maven2/jakarta/json/jakarta.json-api/maven-metadata.xml) lists 2.1.3 as the latest stable 2.1 patch and 2.2.0-M1 as a milestone. |
| [org.eclipse.parsson:parsson:1.1.9](https://repo.maven.apache.org/maven2/org/eclipse/parsson/parsson/1.1.9/parsson-1.1.9.pom) | Runtime provider. [Published release](https://repo.maven.apache.org/maven2/org/eclipse/parsson/parsson/maven-metadata.xml) whose [parent](https://repo.maven.apache.org/maven2/org/eclipse/parsson/project/1.1.9/project-1.1.9.pom) pins precisely API 2.1.3. JUnit and Hamcrest in the provider POM are test dependencies. |

JDK 21 `jar --describe-module` and `jdeps --check` on the published binaries confirmed the API uses java.base and java.logging and Parsson requires jakarta.json at build version 2.1.3 and java.base. The provider declares the JsonProvider service in its module and classpath service file as `org.eclipse.parsson.JsonProviderImpl`. Both jars suffice on a standard JDK with java.xml for XML. Keep the provider off the compile API surface. This is artifact and source verification. Actual service discovery, syntax behaviour and XML controls still require the authorised Java 21 suite.

### Exactly one JSON text

Use a fresh Jakarta streaming JsonParser over the original characters, close it after use and require at least one value, completion of the root and exhaustion through the final hasNext check. Accept objects, arrays, strings, numbers, booleans and JSON null. Reject empty input, incomplete structures, illegal tokens, second roots and non-whitespace suffixes. Permit surrounding JSON whitespace. Do not trim or decode and re-encode the string.

The [API sources](https://repo.maven.apache.org/maven2/jakarta/json/jakarta.json-api/2.1.3/jakarta.json-api-2.1.3-sources.jar) document parsing failures from hasNext as well as next. In the [Parsson sources](https://repo.maven.apache.org/maven2/org/eclipse/parsson/parsson/1.1.9/parsson-1.1.9-sources.jar), JsonParserImpl.NoneContext accepts scalar events including VALUE_NULL. After a complete root, hasNext requests another token and rejects anything except EOF. JsonTokenizer skips space, tab, LF and CR. JsonReaderImpl.readValue returns the first parsed value without that final check. Reading one value alone cannot establish completeness. JsonConfig also documents depth and parsing limits. Finite examples cannot establish arbitrary size support or production resource bounds.

### One well-formed XML document

Use the JDK 21 [DocumentBuilderFactory](https://docs.oracle.com/en/java/javase/21/docs/api/java.xml/javax/xml/parsers/DocumentBuilderFactory.html) built-in provider via newDefaultInstance, a fresh builder and a character InputSource without a retrieval URI. Parse the entire document, require one root, surface errors and fatal errors through a throwing error handler and discard the tree. Return the original string. DOM costs memory proportional to the parsed tree.

Following the [JDK 21 JAXP Security Guide](https://docs.oracle.com/en/java/javase/21/security/java-api-xml-processing-jaxp-security-guide.html), configure before builder creation and fail closed if required controls cannot be installed. Never fall back to permissive parsing.

- Enable namespace awareness explicitly. Enable XMLConstants.FEATURE_SECURE_PROCESSING. Disable validation and XInclude, attach no schema and set XMLConstants.ACCESS_EXTERNAL_DTD and ACCESS_EXTERNAL_SCHEMA to the empty string.
- Disable `http://xml.org/sax/features/external-general-entities`, `http://xml.org/sax/features/external-parameter-entities` and `http://apache.org/xml/features/nonvalidating/load-external-dtd`. Install a rejecting entity resolver as a backstop. Entity expansion settings alone cannot guarantee isolation.
- Enable `http://apache.org/xml/features/disallow-doctype-decl` (D4). This also excludes internal-only DTDs. An inactive XInclude element or schema hint can remain ordinary markup. Never fetch its target. No transformation or schema processing occurs.

## Scope limits

No bespoke JSON key policy, production input limits or parser deployment failure classification is specified. Preserve unexpected provider behaviour for assessment. No execution context, Participant, Pragma, Ergon, Behaviour or interpreter parameters enter the contract. FreeMarker integration, SequentialActionBody, InterpretedActionBody, MethodInvocation, CDI, Harmonia, HCIM, Spring, Spring Boot, schema or structure registries, JSON Schema, XSD validation and workflow engines are excluded.
