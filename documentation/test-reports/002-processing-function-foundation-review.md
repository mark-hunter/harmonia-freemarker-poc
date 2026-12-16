# Independent implementation review — Increment 002 ProcessingFunction Foundation

**Recommendation — REQUEST CHANGES** · 16 December 2026 · For Mark Hunter, Solution Architect

All 93 submitted cases passed. The Java boundary is viable. The evidence does not support Junie's claim that all 55 accepted vectors passed their criteria. Two methods cover their rows fully, 45 cover part and eight substitute another experiment, as detailed below. Several missing checks could pass on the wrong failure phase. There is also a reproducible omission in registration diagnostics. No public contract redesign appears necessary.

This is an independent recommendation. Mark retains acceptance and any subsequent authorisation.

## Candidate and method

Reviewed the working copy of `harmonia-freemarker-poc` (origin `mark-hunter/harmonia-freemarker-poc`), branch `feature/002-processing-function-foundation`, HEAD and accepted baseline `0546d1dc9fdeabf7f149388e901c3c4c1ae301ae`. The index matched HEAD. README, processing concept and POM were modified unstaged. The [design](../design/processing-function-foundation.md), [plan](../test-plans/002-processing-function-foundation.md), [submission](002-processing-function-foundation.md), 15 main and 24 processing test Java files were untracked. HEAD alone cannot reproduce this candidate.

Read AGENTS.md, README, the [concept](../design/processing-concept.md), both accepted 002 documents in full, the submission, [001 results](001-freemarker-fundamentals.md) and [acceptance and corrective verification](001-freemarker-fundamentals-review.md). Inspected the POM and every submitted class including helpers. The following SHA-256 fingerprints identify the working inputs. The Java digest hashes the concatenated `sha256sum` lines for repository-relative processing Java paths in bytewise path order.

| Input | SHA-256 |
|---|---|
| Main and test processing sources | `48c4aada69df3ca8932d162a30307ba262446b6225f6c842d5e04753071910c9` |
| POM | `981528d18629ed0531eb0c9a8a3c098ef14fdce1967c23970bf3d36597cbfcba` |
| Design | `cbb7510873fcf2fc4c83856beb0b02e23601b61961cf6f06a8b3e6a88c70859d` |
| Plan | `3ab6d310513abcfcb281d5ea7f929462afef3c55cd85b04904acff75c8430d0b` |
| Submission | `f7902ae20641dbc1e8aac8f30d8d2b643043d2649dda045977cd1a6e0ef6b943` |

## Execution and regression

From the root I selected Ubuntu OpenJDK 21.0.13.1 in place of default 25.0.5.1. Maven 3.9.12 reported Linux 7.0.0-48-generic amd64, locale en and UTF-8. Clean build finished at 10:01:25 +11:00. Compiler 3.13.0 used javac release 21 on 15 main and 45 test files. Surefire 3.5.6 ran Jupiter.

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
mvn -version
mvn -B clean test
# Preserve clean Surefire reports in session scratch before focused runs
mvn -B dependency:tree
mvn -B dependency:tree -Dscope=runtime
jdeps --multi-release 21 --class-path "$jars" target/classes
# Five separate Maven processes
mvn -B -Dtest=Pf019ConcurrentInvocationTest test
```

Here `jars` denotes the two resolved JSON jars joined by the platform path separator. Both dependency trees succeeded. Compile scope contains Jakarta JSON Processing API 2.1.3, runtime adds Eclipse Parsson 1.1.9. FreeMarker 2.3.35 and JUnit Jupiter 5.14.5 (API, params, engine) are test-scoped. All requested pins match.

| Population | Groups | Plan IDs represented | JUnit cases passed | Failures / errors / skips |
|---|---:|---:|---:|---|
| 001 clean | 14 | 34 | 38/38 | 0 / 0 / 0 |
| 002 clean | 19 | 55 | 55/55 | 0 / 0 / 0 |
| Combined clean | 33 | 89 | 93/93 | 0 / 0 / 0 |
| Additional PF-019 | 1 per run | 2 per run | 10/10 | 0 / 0 / 0 |

I copied clean Surefire XML before repeats, matched suite filenames, method names, source display IDs, submission method listings and plan IDs, and checked case elements and Java versions. TF-004-01 indices 1–3 select low, zero, high for −1, 0, 1. TF-006-02 indices 1–3 cover absent parent, null leaf and present Ada. Every other ID ran once. Git comparison to HEAD showed no change to any tracked source, test resource, 001 plan or historical report. The POM diff adds only the two JSON dependencies. TF-010-02 retains two counted entries, A/Z and `8/none`. TF-012-01 still binds the recorder before construction and uses the valid control. Both passed. The accepted regression baseline stands.

## Blocking findings

1. **High — Shared observation and controls.** [RecordingFunction](../../src/test/java/net/fhirfactory/harmonia/processing/RecordingFunction.java) lines 31–45 counts entry first, then saves a live map reference. It has no independent accepted-call record, rejection calibration, copied entry sequence or attempted-return ledger. No distinction between attempted Java null and no attempt is recorded. Most calls lack caller before-images, per-request deltas, diagnostic and cause checks, registered identity checks and corrected same-route controls. Aggregate zero on a monotonic counter is useful, but does not establish a working route. A total of two across two POST cases could hide zero then two. Fixtures.invoker hides the directory and several exception assertions also construct or register fixtures. Apply shared rules 1–6 throughout, including mutable mutation controls and input labels. Fixtures uses `Decision` instead of `decision`, often changes other metadata and substitutes immutable maps. Exact identities matter here.
2. **High — Missing variants and substituted objectives.** The matrix identifies omitted metadata, directory, snapshot, syntax, output, phase, effects and bypass observations. In particular PF-012-05 can pass if unbound input reaches execution because the replacement recorder returns JSON `true` against XML. PF-016 through PF-019 reuse IDs for different behaviours. Restore the specified procedures and controls under their accepted IDs. Reconcile the submission against assertions after a clean rerun. Method count can stay 55.
3. **High — XML observation and child lifecycle.** PF-012-03/04 and PF-015-04 lack the full isolated, calibrated matrix. Shared-JVM calls referencing external targets lack interception. ChildJvm lines 28–47 can wait five seconds twice after timeout and again in finally, ignoring final wait results. PF-018's jdeps cleanup also ignores its final wait result. Require termination within a single five-second cleanup budget and verify reaping. No timeout occurred here.
4. **High — Concurrent procedures replaced.** Both PF-019 IDs exercise one different scenario. Restore both specified rounds and the corrected control, per-ID observations and common deadline described below.
5. **Medium — Missing Topic in registration failures.** InMemoryProcessingFunctionRegistry lines 23–32 drops available identity on mismatch or null overridden name. A scratch registration with definition `pay/v1` and override `pay/v3` produced only “Processing function identity must match its definition”. The getter-failure path also drops a previously obtained definition Topic. D5 and shared rule 4 require relevant available context. Include the known definition Topic and identify disagreement where known, without copying exception text. No Topic can be required where none is available. This is a diagnostic defect. I observed no incorrectly published binding.

## Individual review dispositions

All rows below are green in JUnit. **Met** covers the accepted row, **Partial** indicates relevant but incomplete evidence and **Substitute** identifies a different primary experiment. Shared omissions in finding 1 apply wherever relevant even when a row highlights only its distinctive gap. PRE requires validation before entry, POST requires validation after one accepted call and a known return attempt. Each method belongs to the matching [PfNNN test class](../../src/test/java/net/fhirfactory/harmonia/processing/). Counts within rows refer to inputs or controls inside a method, never additional JUnit cases.

| Vector | Executed method | Review | Actual evidence and missing criteria |
|---|---|---|---|
| PF-001-01 | `pf001_01_preserveExactIdentity` | Partial | Equal Topics, hash, lookup and three inequalities. Same interned text used twice. No absent lookup for each variant. |
| PF-001-02 | `pf001_02_rejectMissingIdentity` | Met | All five invalid identities individually throw IllegalArgumentException. Nonblank x succeeds. |
| PF-002-01 | `pf002_01_retainMetadata` | Partial | Both names, flags, formats and exact enum set. Optional XML concept and structure unchecked. |
| PF-002-02 | `pf002_02_rejectIncompleteParameter` | Partial | Four nulls, empty and blank rejected, P control succeeds. Uses x and Shape instead of varying only P, constructs Topics inside assertions. |
| PF-003-01 | `pf003_01_describeReturn` | Partial | Two formats and inequality. XML concept and structure unchecked. Default R case differs. |
| PF-003-02 | `pf003_02_requireMetadata` | Partial | Three nulls rejected and complete control. Meaning/Shape replace R and valid Topics are constructed inside assertions. |
| PF-004-01 | `pf004_01_isolateDefinition` | Partial | Adds then clears without replacement or intermediate checks. Only put/remove. Component count alone cannot exclude executable fields. Source confirms metadata only. |
| PF-004-02 | `pf004_02_uniqueNames` | Partial | Exact duplicate rejected. Case and padding controls check size alone, not both keys and names. |
| PF-004-03 | `pf004_03_checkCompleteness` | Partial | Eight negatives including null key/value and missing return. Empty description absent, no paired valid 0 check. Bad maps constructed inside assertion. |
| PF-004-04 | `pf004_04_checkPositionDomain` | Partial | Exact empty and sparse 0/10 maps. R checked only on sparse. |
| PF-005-01 | `pf005_01_deriveIdentity` | Partial | Both default names and distinctness, v1 definition only. Missing v2 readback through interface. Default delegation confirmed in source. |
| PF-006-01 | `pf006_01_publishCapability` | Met | Empty to singleton, equal Topic resolves identical object immediately, zero entries. |
| PF-006-02 | `pf006_02_rejectDuplicate` | Partial | Same and changed-description duplicates rejected, retained identity and singleton checked. Reuses registry, lacks separate pre-captures, entry and diagnostic checks. |
| PF-006-03 | `pf006_03_rejectInvalidRegistration` | Partial | Null, missing definition and v1/v3 mismatch in one directory. Missing null name and distinct v2/v3 setup. No per-attempt retained-definition check or valid v2 controls. Candidate entries unobserved. |
| PF-007-01 | `pf007_01_selectExactVersion` | Partial | Reverse registration and both fresh exact lookups by identity. No zero-entry assertions. |
| PF-007-02 | `pf007_02_refuseFallback` | Partial | Five queries × two failures. Only v1 installed, final names only. No exact follow-up, binding checks or diagnostics. |
| PF-008-01 | `pf008_01_retrieveDefinition` | Partial | Two reads and put/remove only. No resolved-function comparison, entry replacement or iterator removal. |
| PF-008-02 | `pf008_02_freezeNames` | Partial | Old set add x, remove and positioned iterator only. No probes of second snapshot or mutable calibrations. Final directory correct. |
| PF-008-03 | `pf008_03_retainRegistrationMetadata` | Partial | Two equal lookups with unchanged read count. No asserted direct or registration increases, v2 insertion or post-insertion repeat. A constant counter could pass. |
| PF-009-01 | `pf009_01_sortNumerically` | Partial | Three caller types with 0–10 declaration. Checks received keys only, descending callers only afterwards. Missing copied pairs, all caller traversals and individual deltas. |
| PF-009-02 | `pf009_02_protectSnapshot` | Partial | Three probes after return only. No iterator removal, in-call probes or repeated post-edit checks. Only final retained contents after replace/add/clear. |
| PF-009-03 | `pf009_03_traceSnapshot` | Partial | Valid sparse call edits caller in callback. Only final observations. Missing before/during comparisons, malformed position 10 and corrected control. |
| PF-010-01 | `pf010_01_optionalGap` | Partial | Full then gap invoked. Only final map equality, no full result or sequence assertion. |
| PF-010-02 | `pf010_02_mandatoryValues` | Partial | Missing 0 and missing 2 give validation and total zero. Neither restoration control. |
| PF-010-03 | `pf010_03_unknownPositions` | Partial | Extra 3, −1 and null key give validation and total zero. No individual key verification or removal controls. |
| PF-010-04 | `pf010_04_nullValues` | Partial | Both nulls supplied. No containsKey checks. One aggregate entry after different control dropping 1. No retained optional JSON null control. |
| PF-010-05 | `pf010_05_emptyAndAbsent` | Partial | Both empty/null pairs and mandatory empty attempted. No observed empty pairs or corrected calls. Mandatory case includes registration and lacks zero-entry check. |
| PF-011-01 | `pf011_01_rootCategories` | Partial | All seven literal roots checked at key 0. Missing exact call counts, full pairs, caller and result checks. |
| PF-011-02 | `pf011_02_malformedJson` | Partial | Eight specified invalid inputs, zero entries, one true control for the batch instead of eight paired controls. |
| PF-011-03 | `pf011_03_exhaustJson` | Partial | Six suffix failures, four whitespace successes only on true. Other five prefixes untested with whitespace. No PRE counts. |
| PF-012-01 | `pf012_01_acceptXml` | Partial | Both exact documents each invoked twice on separate fixtures. Second checks input only. XML return substituted. |
| PF-012-02 | `pf012_02_completeDocument` | Partial | Seven invalid documents through helper that includes registration and hides recorder. One bound control on fresh route. No PRE proof. |
| PF-012-03 | `pf012_03_blockDtd` | Partial | Five DTD variants outside child, internal entity used instead of declaration alone. One alternate external DTD in child. Missing per-target interception, PRE and plain-root controls. |
| PF-012-04 | `pf012_04_inertHints` | Partial | Two hints complete in shared JVM. No interception or exact input checks. |
| PF-012-05 | `pf012_05_preserveXml` | Partial | Lexical success with constant result rather than echo, altered namespace quotes. Unbound case can fail on output. No restoration. |
| PF-013-01 | `pf013_01_preserveMixed` | Partial | Exact mixed strings and XML result. Map equality ignores order, caller traversal unchecked. Metadata differs. |
| PF-013-02 | `pf013_02_enforceFormats` | Partial | Two simplified wrong-format pairs, no swap of originals. One simplified valid call, no PRE evidence. |
| PF-014-01 | `pf014_01_traceSuccess` | Partial | Input-derived paid result, one v1 and zero decoy entries. No recording directory, event order, in-call mutation probes or return attempt trace. |
| PF-014-02 | `pf014_02_businessDecline` | Partial | Exact unknown string, one entry and false. Unconditional constant, no recorded decline decision. |
| PF-015-01 | `pf015_01_preserveResult` | Partial | Five JSON outputs and one XML. Only null, false and empty array match requested literals. Missing nested object, Zoë, exponent, true, exact padded object and both specified XML documents. |
| PF-015-02 | `pf015_02_absentResult` | Partial | Two JSON failures with aggregate entries. Neither XML case, independent attempt count nor valid replacements. |
| PF-015-03 | `pf015_03_completeResult` | Partial | Four JSON failures with aggregate entries. All four XML failures absent. No exact attempts or recovery. |
| PF-015-04 | `pf015_04_secureXmlOutput` | Partial | Bare DTD, changed XInclude and child external DTD only. Missing internal, general and parameter entity cases, schema hint and calibrated POST/success matrix. |
| PF-016-01 | `pf016_01_preExecutionPhases` | Partial | Unknown with valid true then known with malformed brace. No unknown pay/v9 with same malformed bracket, no corrected v1. |
| PF-016-02 | `pf016_02_wrapRuntimeFailure` | Substitute | Wraps IllegalStateException. None of the four input/output JSON/XML parser cause checks. |
| PF-016-03 | `pf016_03_preserveExecutionException` | Partial | Existing execution exception identical but lacks Topic. Ordinary runtime tested under 02. Neither nested framework exception, acceptance/attempt checks nor recovery. |
| PF-016-04 | `pf016_04_propagateError` | Substitute | AssertionError identity instead of four direct superclass and sentinel-cause checks. |
| PF-016-05 | `pf016_05_returnPhase` | Substitute | Malformed result instead of Error. The 04 method lacks accepted/return counts and subsequent success. |
| PF-016-06 | `pf016_06_protectDiagnostics` | Partial | One malformed safe/v1 position 3 check. Missing pay/v1 position 12 five-path matrix, both markers, cause identity and contaminated detector control. |
| PF-017-01 | `pf017_01_successEffect` | Substitute | Successful append only. No staged A/throw/B, retry-sensitive sentinel or successful recovery. Method 02 partially exercises throw. |
| PF-017-02 | `pf017_02_noRollbackOrRetry` | Substitute | Always throws after one effect. No malformed return, attempt record or explicit second success. |
| PF-018-01 | `pf018_01_independentClasspath` | Partial | Isolated child confirms absence, provider, total two and mediated true. No exact input per path, direct result or separate deltas. Includes all test classes. |
| PF-018-02 | `pf018_02_inspectDependencies` | Substitute | Runs jdeps, useful for 01. Neither malformed-input nor malformed-return direct versus mediated comparison. |
| PF-019-01 | `pf019_01_overlapCalls` | Substitute | Three rounds of two successes and two failures. No single-instance A–D echo round. |
| PF-019-02 | `pf019_02_boundedCleanup` | Substitute | Same helper once. No versioned A–D outcomes, isolated D failure or corrected four-call control. |

## Architectural assessment and independent observations

The following scratch observations used disposable Java 21 processes with assertions enabled, compiled main classes and the two JSON jars. I ran the submitted children separately with test classes also present. These checks used a 30-second process limit and five-second kill allowance. They supplement source review and do not count towards submitted coverage.

### D1–D3 — Identity, metadata and registry

[Main package](../../src/main/java/net/fhirfactory/harmonia/processing/) contains 14 public types and one internal validator. Topic preserves the String and uses record equality and hashing. Null and isBlank inputs fail with IllegalArgumentException. SerialisationFormat has exactly JSON and XML. FunctionParameter and FunctionReturn require all references, preserve semantic and structure Topics and fix syntax. Parameter names are nonblank and retain whitespace. ProcessingFunctionDefinition requires identity, description, map and result, checks positions and values, uses exact HashSet name uniqueness and wraps a private TreeMap. Empty and sparse maps work. No executable, mutable parameter or caller view is retained. Only invocation needs ordering, but the extra ordering here is harmless.

ProcessingFunction derives its name from the definition and owns semantics and effects. ProcessingFunctionRegistry and InMemoryProcessingFunctionRegistry use one private Registration pair per exact Topic. Validation precedes putIfAbsent. Rejections do not mutate previously published state. Unknown and null lookups fail at the common resolution helper. Set.copyOf detaches discovery. The default name may read the supplier again during registration. Discovery and invocation use the stored object. My recorder saw zero additional supplier reads across representation trials after registration. Stability while registered remains the supplier's duty. No scanning, removal, replacement or version inference. D1–D3 are supported, subject to the diagnostic finding under D5.

### D6 — Snapshot and invocation

ProcessingFunctionInvoker exposes one operation. DefaultProcessingFunctionInvoker lines 20–57 resolve then fetch the retained contract before any map access. Lines 60–77 traverse caller entries once into a new no-argument TreeMap by individual puts. No SortedMap constructor, inherited comparator or alias. Null entries fail during capture, negative positions cannot be declared and fail membership. The sole exposed object is an unmodifiable sorted view over private storage. Integer keys and String values are immutable. Java collection wrappers also protect entries, iterators and range views. No caller reread follows capture.

Lines 27–41 pass the same local reference through allowed/required checks, ordered syntax traversal and execute. No gap filling. The return check follows execution and returns the original reference. This source trace addresses PF-009-01/03 and PF-014-01 even where the tests cannot. During a separate call I cleared the original map, still observed 0→7 and saw UnsupportedOperationException on insert, existing removal, entry replacement and positioned iterator removal with unchanged contents each time. This samples four paths. The broader immutability assessment relies on private ownership and JDK contracts. Callers must prevent mutation during capture.

### JSON completeness

RepresentationValidator lines 42–82 shares a factory and creates a fresh streaming parser over each original StringReader. Try-with-resources closes it on success and failure. Root state, depth and completion are local. Scalars include both booleans and null. Nested containers must close. The loop calls hasNext through exhaustion, so Parsson can report suffixes there as well as in next. No trimming or rewriting.

On each boundary I exercised seven roots padded with space/tab and CR/LF, all eight malformed and six suffix examples from PF-011. All 14 padded trials preserved text. All 28 negative trials gave validation failure with JsonParsingException in the chain, zero entries on input and one on output. No claim about arbitrary size, duplicate keys or semantic validity follows.

### D4 — XML restrictions and interception

The actual validateXml path at RepresentationValidator lines 84–127 creates the JDK default factory per parse, sets namespace awareness and secure processing, disables validation and XInclude, attaches no schema, sets both external DTD and schema access to empty, disables external general and parameter entities and external DTD loading, and disallows DOCTYPE before builder creation. The builder rejects entity resolution, throws on SAX warnings, errors and fatal errors and parses a complete character InputSource without retrieval URI. The tree is discarded. Setup failure cannot fall back to another parser. I inspected the actual calls, without relying on the unused duplicate factory or claiming independent runtime readback of every flag. No configuration failure was injected.

I reran XmlInterceptionProbe directly. Before and after controls each reported one connection and one stream. The permissive parser reported two combined events. Both framework paths rejected the external DTD with zero connections and streams. The observer is connected for HTTP. However, lines 26–82 use distinct control, calibration and external.dtd targets and bracket both trials together. Lines 101–126 return an empty stream instead of refusing openConnection. No entry counts establish phase. Most DTD examples and both hint types run outside this handler. A parser exception alone cannot demonstrate absence of access.

In a separate disposable JVM I installed a locally refusing HTTP handler before parsing. I checked the exact URL and one refusal immediately before and after each targeted trial. The following results are independent of the submitted probe.

| Documents | Input | Return | HTTP observations |
|---|---|---|---|
| Bare and internal-only DOCTYPE | 2 rejected before entry | 2 rejected after entry | No opens |
| External DTD, general and parameter entities (d, e, p) | 3 rejected before entry | 3 rejected after entry | Zero intervening opens, 12/12 controls |
| XInclude and schema hints (i, s) | 2 exact successes | 2 exact successes | Zero intervening opens, 8/8 controls |

The seven PF-012-02 malformed documents and plain true also failed on each boundary. XML rejections retained SAXParseException. This is evidence for these documents, this HTTP observation point and the selected JDK. It cannot establish isolation across other providers, all protocols or arbitrary workloads. DOM memory use grows with the parsed document.

### D5 — Failure origin, diagnostics and effects

ProcessingFunctionException directly extends RuntimeException. FunctionResolutionException, FunctionValidationException and FunctionExecutionException directly extend that base. All four have message and message/cause constructors. Only execute is inside the translation block at invoker lines 40–46. Existing execution failure is rethrown by identity, any other RuntimeException becomes its direct cause in a new execution failure. Neither Error nor Throwable is caught. Resolution, contract, syntax and result failures remain outside. The submitted AssertionError identity test passed under the wrong vector. Scratch calls confirmed unchanged execution exception and direct cause identity for IllegalStateException and both nested framework failures.

Framework text uses Topic, position when applicable, format and fixed details. No automatic argument, result or underlying message interpolation was found. Exception classes add no diagnostic fields. Preserved parser and user causes may contain information, as may an unchanged function-originated exception. Logging whole chains needs separate judgement. Registration context is incomplete as described in finding 5.

There is one execute site and no retry, compensation or rollback. Separate probes appended A and then threw a sentinel or returned a malformed brace. Both left exactly [A] after one entry with execution and validation failures respectively. Only explicit second requests produced [A,A,B] and [A,A]. These are observable local effects, with no durable delivery guarantee.

### Architectural independence

The runtime tree has only JSON-P and Parsson. Independent jdeps on all main classes found java.base, java.xml and jakarta.json-api-2.1.3.jar with no unresolved references. No FreeMarker, CDI, Harmonia runtime, HCIM, Spring or interpreter dependency occurs. The project package name is local. ChildJvm builds its classpath from code sources for main classes, the entire test output and those two jars. FreeMarker Configuration and Jakarta CDI class lookups failed as intended. IndependentJavaCaller reported `org.eclipse.parsson.JsonProviderImpl` and two combined entries with mediated true.

A separate plain caller without target/test-classes used 0→7 and received true directly and through the invoker, one entry each. In a further check, permissive direct execution accepted an incomplete array and returned true. Mediated input validation added zero entries. With valid input the direct path returned an incomplete object and mediated output validation failed after one additional entry. Provider discovery needs no container here. Direct callers assume all preparation and checking duties.

### Concurrency

Pf019ConcurrentInvocationTest lines 23–115 uses four fixed workers, one gate released after submission, two pre-registered functions and a shared invoker per round. RecordingFunction increments atomically and briefly synchronises its list update. The four-party barrier inside the result callback is outside that lock and genuinely establishes overlap in execute. Each round checks two true results, two validation failures, two entries per function, within-function reference inequality, grouped retained numeric texts 1/2 and 3/4 and failed put attempts. The clean run and five repeats completed 24 such rounds, 96 calls. Focused Surefire suite seconds were 0.098, 0.096, 0.088, 0.093 and 0.097. No observed timeout or cleanup failure.

The callback never reads its map across the barrier. Grouped values and constant results cannot detect within-group swaps. There is no explicit worker resolution identity, active-ID action, per-ID before/after record, caller comparison, full singleton check, attempted malformed return or corrected round. Gate, barrier and each future get fresh 30-second budgets. Failure can stop collection early. Finally opens the gate, calls shutdownNow and checks termination in five seconds without explicit outstanding-future cancellation.

I separately sampled three four-worker rounds with fresh barriers, per-round shared registry and invoker, identity checks, per-ID retained and caller checks, one remaining-time deadline per round and checked shutdown. Each tripped once with A–D active, four entries and four distinct maps. Echo returned quoted A/B/C/D. The split round returned quoted v1A, v2B, v1C and only D failed return validation after recording an opening brace. A fresh corrected round returned quoted v2D alongside the other three. These observations support feasibility. They do not replace PF-019. Parser instances and traversal state are local by inspection. No inference about simultaneous parsing, concurrent registration, arbitrary function safety or all schedules is justified.

## Engineering quality and optional improvements

The public boundary is compact. Records, JDK collections, the registration pair and a package-private validator keep policy readable. The registry and invoker need no further layers. A concurrent map is a reasonable implementation choice, though the registry's “thread-safe” JavaDoc should qualify the supported publication assumptions. No speculative orchestration or integration infrastructure appeared.

- **Low — Maintainability.** RepresentationValidator lines 129–146 duplicates setup in unused configuredFactoryForTests. It could drift from the real path. Remove the unused copy in authorised work. Avoid testing a parallel configuration.
- **Low — Documentation.** Public interfaces and record components generally explain intent. Several fields and helpers lack JavaDoc, including snapshot, validateContract, parser methods and runConcurrentRound. Make lifetime, stable registration, direct-call responsibility and failure semantics clear at the API. Test names and comments sometimes overstate assertions. Give loop failures useful variant labels.
- **Low — Evidence accuracy.** A separate javac -Xlint:deprecation pass located the warning at XmlInterceptionProbe line 65, the URL(String) constructor. The existing unchecked SubtractMethod warning belongs to 001. Junie's historical six failing constructor cases cannot be independently reconstructed from this working copy. No retrospective failures are needed.

## Readiness for Increment 003

Exact lookup, required results, sparse positional inputs, preserved representations and phase-specific exceptions appear sufficient for a Java caller to make successive invocations without a public API change. The same boundary leaves interpreter choice open. The experiments do not settle name-to-Topic mapping, chaining semantics, partial-effect policy, schema or business validation, parser deployment failures, production resource limits or runtime integration. Sequential and interpreted processing, CDI and Harmonia adoption remain deferred.

**Hold advancement pending correction and independent re-verification of the blocking findings.** Preserve the 001 baseline and reconcile all variants and controls against the accepted plan in the next evidence submission. No implementation, test, configuration, baseline document or index changes were made by this review. No acceptance or further increment is authorised here.
