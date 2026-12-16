# Increment 002 — ProcessingFunction Foundation Test Plan

**On 16 December 2026, Mark Hunter, Solution Architect, accepted the [design, including D1–D6](../design/processing-function-foundation.md#accepted-architectural-decisions), and this Test Plan with the PF-009-01 source inspection and failing-first evidence clarifications.** Acceptance covers all 19 groups. All 55 vector identifiers remain unchanged. Implementation and execution have not begun. Implementation requires separate Solution Architect authorisation.

Baseline `harmonia-freemarker-poc`, branch `feature/002-processing-function-foundation`, commit `0546d1dc9fdeabf7f149388e901c3c4c1ae301ae`. Preserve the [001 plan](001-freemarker-fundamentals.md), [results](../test-reports/001-freemarker-fundamentals.md) and [corrective evidence](../test-reports/001-freemarker-fundamentals-review.md). The question here is whether Java callers can reliably discover and invoke a capability using only its declared information contract.

## Decision coverage and revisions

All original 50 identifiers remain stable. The five additions isolate observations that need their own setup or failure controls. Ranges below include both endpoints.

| Decision | Existing coverage and strengthened assertions | New vectors and purpose |
| --- | --- | --- |
| D1 | PF-001-01–02, PF-002-01–02, PF-003-01–02 and PF-004-01–03 cover mandatory metadata, exact text and failure at construction | — |
| D2 | PF-004-03–04, PF-009-01, PF-010-01–05 and PF-011-01 distinguish sparse, empty, omitted, Java-null and JSON null inputs | — |
| D3 | PF-005-01, PF-006-01–03, PF-007-01–02 and PF-008-01–02 check stable identity, unchanged registrations and exact discovery | PF-008-03 distinguishes retained metadata from a fresh supplier lookup |
| D4 | PF-012-01–04 and PF-015-01, PF-015-03–04 apply namespace and DTD restrictions on both paths | PF-012-05 checks lexical preservation through input and output |
| D5 | Shared diagnostic checks apply throughout. PF-016-01–04, PF-017-01–02 and PF-019-02 distinguish failure origin and retained effects | PF-016-05 checks Error escape. PF-016-06 checks diagnostic context and payload exclusion |
| D6 | PF-009-01–02, PF-010-01, PF-014-01 and PF-019-01–02 check ordered, stable per-call data | PF-009-03 checks validation and execution use the same independent snapshot |

## Shared procedure and acceptance criteria

The 19 groups contain 55 vectors. Each numbered row is one vector. Its last column gives the mandatory assertions and pass criteria, in addition to these shared rules. Every listed variant and control must pass independently. Use descriptive JUnit 5 names including the vector ID and distinguish parameter cases by input label. A wrong phase, unrelated exception, missing observation, skip, timeout or cleanup failure fails the vector. No console-based checks. Keep fixtures small, UTF-8 and local to the case. Document classes and methods with JavaDoc.

1. **Default setup.** Use distinct Topics for concept and structure fields. Parameter P is `(amount, Money, AmountShape, JSON, true)`, return R is `(decision, DecisionShape, JSON)`. Definition F is `(pay/v1, Pay invoice, {0→P}, R)`. Use a fresh function supplying F and inheriting the default name. For invocation rows register it in a fresh registry used by the invoker. Default input is a mutable insertion-ordered map `{0→7}`. All representation examples are literal Java string contents, including quotation marks where shown. Java null is explicitly labelled. Default result is `true`. Change only the fields specified. X denotes XML format.
2. **Observe entry first.** Increment an independent entry counter as the first action of execute, before argument access, decoding, validation, recording or throwing. Independently record the observed entries in encounter order, accepted arguments after fixture checks, business effects and attempted returns. A fixture must never sort or repair input. Calibrate with a direct deliberately rejected argument on a separate fixture and require one entry, zero accepted arguments. No registry operation may execute a function. Assert zero entry deltas across registration, lookup and discovery.
3. **Invoke** means call invoke once with the named Topic and supplied map. For success require normal completion, exactly one entry and one accepted call to the intended function, zero others, exact ordered key/string pairs and exact result. Compare strings character for character. For every non-null caller map, compare contents and encounter sequence with an independent before-image even on failure. Use null-capable collections for null cases. For order checks compare lists of copied pairs, never Map equality alone.
4. **Failure shorthand.** RES, VAL and EXE mean FunctionResolutionException, FunctionValidationException and FunctionExecutionException respectively. PRE means VAL with zero entries, accepted calls, returns and effects for that request. POST means VAL after exactly one entry, one accepted call and the indicated attempted return. EXE requires one entry. No failure produces a successful result. Inspect the causal chain by identity for injected exceptions and public parser types for genuine syntax errors. Do not depend on vendor messages. For each framework failure check the relevant Topic where available and offending numerical position where applicable, including missing, unknown and malformed parameters. Check that framework-generated diagnostics omit payloads. Inspect preserved causes separately. For unchanged EXE use a fixture supplying its own Topic context. PF-016-06 supplies distinctive markers for explicit leakage checks.
5. **Prove observability.** Isolate the operation under the exception assertion. Construct bad inputs beforehand except when construction itself is under test. Check the specific bad field or key is present as intended. For every PRE case verify the registered instance by identity and after the zero checks run a corrected request through the same route and recorder, asserting a one-entry delta. For unknown names use a registered neighbour as the control. For POST and EXE, unless the row specifies a separate control round, switch the same fixture to a valid result after inspecting failure and verify one further successful call. Record deltas separately. Pair invalid constructors and registrations with valid counterparts. Exercise mutation attempts on populated targets with operations that change an ordinary mutable copy, proving that change first.
6. **Immutability checks** on maps mean attempt insertion, removal of an existing key, entry setValue and iterator removal on a positioned iterator. Require UnsupportedOperationException for each and unchanged contents after each. Capture observations inside execute and assert them outside so framework translation cannot hide failures. Verify invocation ordering again after the probes.

## PF-001 — Topic semantics

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-001-01 Preserve identity | Separate strings containing ` Pay/v1 `, plus trimmed, case-changed and v2 variants | Construct, compare and retrieve through a hash map | Exact value semantics | Original spaces intact, equal pair symmetric with equal hashes and interchangeable lookup, each variant unequal and absent |
| PF-001-02 Reject missing identity | Java null, empty, space, tab plus LF, EM SPACE | Construct separately | Each rejected | No instance, IllegalArgumentException per D1, adjacent nonblank text accepted |

## PF-002 — Parameter definition

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-002-01 Retain metadata | P and optional XML variant named ` note ` with both spaces | Construct and inspect all components and format enum | Distinct contracts | Exact names, concepts, structures, formats and flags, enum set exactly JSON and XML |
| PF-002-02 Detect incomplete parameter | P with each reference independently Java null, then empty and blank name | Construct each (D1) | Rejected | IllegalArgumentException for every variant, unchanged P succeeds |

## PF-003 — Return definition

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-003-01 Describe result | R in JSON then XML | Construct and read back | Format fixed for each | Exact concept, structure and selected format, records differ |
| PF-003-02 Require metadata | R with each reference Java null in turn | Construct (D1) | Rejected | IllegalArgumentException for all three, complete R succeeds |

## PF-004 — Function definition

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-004-01 Isolate definition | F from mutable source | Replace P, add another position and clear source, inspect after each, probe accessor mutations | Immutable snapshot | Source changes observed, F always holds original 0→P and exact name, description and R. Inspect record components and fields for metadata only, no executable reference |
| PF-004-02 Enforce unique names | P at 0, optional XML parameter at 1 also named amount | Construct, then independently change second name to Amount or space-padded amount (D1) | Duplicate rejected, case and space variants distinct | IllegalArgumentException for duplicate, both positions and names preserved for control |
| PF-004-03 Check completeness | F with each reference Java null separately, blank or empty description, null key, negative key or null parameter | Construct each (D1, D2) | Invalid definition rejected including missing return | Each raises IllegalArgumentException, valid position 0 accepted |
| PF-004-04 Check position domain | Empty map then keys 0 and 10 with distinct names | Construct (D2) | Both accepted | Exact key sets, no inferred parameters, R present in both |

## PF-005 — Function identity

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-005-01 Derive name | Two default-method fixtures supplying F and its v2 counterpart | Read definitions and names through interface, inspect default method | Definition governs identity | Returned definitions equal supplied records, names match each respective Topic, distinct across versions, default delegates to definition |

## PF-006 — Function registration

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-006-01 Publish capability | Empty registry, F function | Register and resolve | Available immediately | Initially empty, then singleton name and same executable by identity |
| PF-006-02 Protect existing binding | F registered, same instance then distinct function with equal Topic and changed description in separate runs | Capture all bindings, definitions and names, then register duplicate | Rejected without replacement | VAL (D3), singleton names, same executable and retained definition by identity, all captured state unchanged |
| PF-006-03 Reject invalid registration | Existing v1, candidates Java null, null definition, valid v2 definition with overridden name returning Java null or v3 | Capture directory before each attempt, register candidate, then valid v2 in each fresh run | Invalid candidates never published (D3) | VAL, exact original name set, v1 executable and retained definition by identity after rejection, valid v2 then resolvable |

## PF-007 — Function resolution

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-007-01 Select exact version | Distinct v1 and v2 functions registered in reverse order | Resolve newly constructed equal Topics | Independent exact matches | Each result identical to its own function, never the other |
| PF-007-02 Refuse fallback | Same directory, queries pay, pay/v3, Pay/v1, space-suffixed v1 and Java null (D3) | Call resolve and getDefinition separately | Each lookup fails | RES for both operations per query, directory unchanged, exact v1 still succeeds |

## PF-008 — Function discovery

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-008-01 Retrieve immutable metadata | F registered | Read definition, probe parameter mutations, read again | Stable contract | Both reads equal F in full and match resolved function's definition, immutable checks pass |
| PF-008-02 Freeze names | v1 registered | Capture set, register v2, capture again, try add v3, remove v1 and iterator removal on each | Immutable point-in-time sets | Each mutation throws UnsupportedOperationException, old set exactly v1, new and registry sets exactly v1 and v2 independent of order |
| PF-008-03 Retain registration metadata | Stable function always returns the same F and counts definition reads, including indirect reads through its default name | Verify counter advances on a direct read. Register, note count, query getDefinition twice with equal Topics before and after registering v2, resolve v1, then directly recheck its name and definition | Discovery uses the validated registration object | Registration increased count, each discovery returns the very same F without additional supplier reads during discovery. Resolved function identical, direct checks still give v1 and F. Inspect storage of validated definition |

## PF-009 — Parameter ordering

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-009-01 Sort numerically | Declare JSON positions 0 through 10 named p0…p10, mandatory only 0, 2, 10. Supply 10→100, 2→20, 0→0 in LinkedHashMap, reverse TreeMap and HashMap | Record actual traversal then invoke each | Same ascending sequence | First two callers demonstrably descending, every observed list exactly [(0,0),(2,20),(10,100)], caller traversal intact. Inspect the snapshot construction in source and verify that it establishes natural ascending numerical key order independently of the caller’s map implementation or comparator. Check specifically for accidental comparator inheritance through the `TreeMap(SortedMap)` constructor |
| PF-009-02 Protect invocation map | Default mutable caller | Probe received map inside execute, retain reference, then after return replace 0 with 8, insert 2 and clear caller in sequence | Immutable during call, detached afterwards (D6) | All mutation checks pass, observe each caller change, retained map stays exactly 0→7 after every change and still rejects mutation |
| PF-009-03 Trace snapshot ownership | Sparse JSON definition with mandatory 0 and 10, mutable caller in descending order 10→9, 0→7. Repeat with malformed 10→`[` | Invoke each. During valid execute, after recording entry and arguments, have the caller fixture replace 10 and remove 0 in the original map. Compare retained pairs again. Trace source from capture through both validation steps to execute | Caller changes after capture cannot reach validated data | Check caller unchanged up to deliberate edits and changed only as directed afterwards (exception to shared before-image check). Same immutable pairs [(0,7),(10,9)] before edits, after edits and after return. Malformed case PRE, corrected control succeeds. Require source evidence of snapshot before contract and syntax checks, same map reference passed to execute, no caller reread. No mutation during capture |

## PF-010 — Parameter validation

Use three JSON positions 0, 1, 2 named a, b, c. Only b is optional. Full input supplies 7, 8, 9 respectively.

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-010-01 Keep optional gap | Full input then omit 1 | Invoke each | Both succeed | Exact pairs for 0,1,2 then only 0→7 and 2→9, no placeholder |
| PF-010-02 Require mandatory values | Full input minus 0 then minus 2 independently | Invoke | Missing required position | PRE for each, restoring key succeeds |
| PF-010-03 Reject foreign keys | Full input plus 3, −1 or Java-null key (D2), each mapped to 7 | Invoke separately | Unknown or invalid position | PRE for each, removing only extra entry succeeds |
| PF-010-04 Reject Java null | Full input with value at 0 or 1 replaced by Java null | Verify containsKey then invoke | Present null invalid even when optional | PRE for each, replacing by JSON text `null` succeeds with key retained |
| PF-010-05 Distinguish empty from absent | Zero-parameter and all-optional functions (D2), each with empty map then Java-null map | Invoke each | Only explicit empty accepted | Empty observed map and normal result for both, null gives PRE for each. Repeat empty with mandatory 0 and require PRE, supplying 0 succeeds |

## PF-011 — JSON representation

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-011-01 Accept all root kinds | Position 0 separately `{"a":[1,null]}`, `[]`, `"Zoë"`, `-1.20e+3`, `true`, `false`, `null` | Invoke each | Valid single texts | Exact original strings received including quotes, exponent and four-character null |
| PF-011-02 Reject malformed text | Empty, whitespace only, `{`, `[1,]`, `"open`, `01`, `NaN`, `tru` | Invoke each | No complete valid text | PRE each, corrected single root succeeds |
| PF-011-03 Require exhaustion | `{} []`, `true false`, `null!`, `"a"0`, `7x`, `[] /*x*/` | Invoke then repeat with suffix replaced by space, tab, CR and LF | Extra content rejected, trailing JSON whitespace allowed | PRE each, each valid prefix plus exact whitespace reaches function unchanged |

## PF-012 — XML representation

Use X at 0 with `<r/>` as the default valid input. For external references use only synthetic identifiers under `http://pf.invalid/`. In a disposable isolated JVM with the same provider and configuration, intercept HTTP via a test-only Java URLStreamHandlerFactory before parsing. Count opens and refuse them locally, with no real connection. Confirm interception for the exact target by explicitly attempting openConnection before and after each trial, requiring one additional observed refusal each time. Attribute only intervening events to validation. Bound the child wait and terminate and reap on failure. Never install a global handler in the shared test JVM. Inspect effective factory settings and the rejecting resolver on the actual parser path. A parser error alone or an unreachable host cannot demonstrate zero retrieval.

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-012-01 Accept well-formed documents | `<r/>` and `<?xml version="1.0"?><r a='1'>A &amp; B</r>` | Invoke each | Valid XML | Exact declaration, quotes and entity spelling preserved |
| PF-012-02 Require complete document | Empty, whitespace only, `<r>`, `<a></b>`, `<a/><b/>`, `<r/>tail`, unbound `<p:r/>` (D4) | Invoke separately | Malformed or namespace-invalid | PRE for each, bound prefix control succeeds |
| PF-012-03 Block DTDs and entities | Prefix `<r/>` with `<!DOCTYPE r>`, `<!DOCTYPE r SYSTEM "http://pf.invalid/d">` or `<!DOCTYPE r [<!ENTITY x "ok">]>`. Also use `<!DOCTYPE r [<!ENTITY x SYSTEM "http://pf.invalid/e">]><r>&x;</r>` and `<!DOCTYPE r [<!ENTITY % p SYSTEM "http://pf.invalid/p">%p;]><r/>` | Invoke each with interception | D4 rejects all declarations | PRE each, zero target opens, controls observed for each external target, plain root succeeds |
| PF-012-04 Leave hints inert | `<r xmlns:xi="http://www.w3.org/2001/XInclude"><xi:include href="http://pf.invalid/i"/></r>` and `<r xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:noNamespaceSchemaLocation="http://pf.invalid/s"/>` | Invoke separately with interception, review design controls | Ordinary markup only | Exact inputs accepted, zero opens with working controls, namespace awareness and all required settings applied before parsing, no permissive fallback |
| PF-012-05 Preserve XML syntax | XML argument and XML return, echo `<p:r xmlns:p="urn:pay" p:id='7'><![CDATA[A < B]]>&amp;&lt;&gt;&apos;&quot;&#65;&#x41;</p:r>` | Invoke, compare at entry and caller receipt, then remove only the namespace binding | Bound document accepted unchanged, unbound prefix rejected | Exact text including prefix, attribute quotes, CDATA delimiters, five predefined entities and both numeric spellings at both boundaries. Unbound case PRE, restored binding succeeds |

## PF-013 — Mixed representations

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-013-01 Preserve mixed input | P and mandatory XML note at 1, caller supplies 1→`<n a='1'/>` then 0→`{ "z": 1.00, "a": "\u0041" }` with surrounding spaces | Invoke with XML return `<ok/>` | Independent formats | Exact ordered strings including spaces, escape spelling, field order and quotes, exact XML result |
| PF-013-02 Enforce declarations | Same contract, replace only 0 by `<r/>`, only 1 by `true`, then swap both original texts | Invoke separately | No auto-detection | PRE each even when the first position is valid, original pair succeeds |

## PF-014 — Successful invocation

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-014-01 Trace full path | Recording registry delegates to real directory with F and v2 decoy, valid 0→7, F returns `{"paid":7}` based on input | Invoke v1, record resolution, entry, observed arguments, return and caller receipt | Correct capability used once | Successful v1 resolution precedes sole entry, immutable checks pass inside function, exact attempted return precedes identical receipt, v2 untouched. Inspect source for resolution, snapshot capture, contract then syntax checks on that snapshot, same snapshot at entry and return check before delivery |
| PF-014-02 Separate business meaning | P describes Money, function declines JSON string `"unknown"` by returning `false` | Invoke | Syntax sufficient for entry, decline is success | Function receives exact string, records one decline and caller receives literal false without exception |

## PF-015 — Return validation

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-015-01 Preserve valid result | R with each PF-011-01 root and space-padded `{ "z": 1.00, "a": 2 }`, XML R with both PF-012-01 documents | Invoke once per result | Declared syntax accepted | Attempted and received strings identical including JSON null, whitespace and XML spelling |
| PF-015-02 Reject absent result | JSON then XML R, function returns Java null or empty string | Invoke each | Mandatory result missing or invalid | POST each, distinguish attempted Java null from no attempt using separate count |
| PF-015-03 Check complete result | JSON R returns `[1,]`, `{}{}`, `null x` or `<a/>`. XML R returns `<a>`, `<a/><b/>`, unbound `<p:r/>` or `true` | Invoke separately | Malformed, trailing or wrong format fails | POST each, exact attempted text, valid replacement in declared format succeeds |
| PF-015-04 Secure XML output | XML R returns every PF-012-03 document including bare DOCTYPE and internal-only DTD, then both PF-012-04 documents | Invoke under the same interception controls | Same restrictions as input | POST for DTD cases (D4), exact success for both inert hints, zero opens each and both control deltas verified for every external target |

## PF-016 — Failure propagation

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-016-01 Locate resolution failure | F registered, unknown pay/v9 with malformed 0→`[` | Invoke unknown, then v1 with same map, then corrected v1 | Resolution takes precedence | RES and zero entries, then PRE, then one success. Inspect resolution before argument access |
| PF-016-02 Preserve syntax cause | JSON `[1,]` and XML `<a></b>` in matching declarations, independently as argument and result | Invoke and walk cause chain | VAL in correct phase | PRE for inputs, POST for outputs, JsonParsingException or SAXParseException respectively retained |
| PF-016-03 Translate processing failure | Function throws pre-created IllegalStateException, existing FunctionExecutionException, FunctionResolutionException or FunctionValidationException after acceptance | Invoke each, compare objects | EXE in all four (D5) | One accepted input, no return, existing EXE same object, otherwise exact injected object as direct cause, including both nested framework failures |
| PF-016-04 Check hierarchy | Distinct sentinel cause for each of four framework types | Construct with cause, inspect direct superclasses | All unchecked and cause-capable | Base directly extends RuntimeException, three leaves directly extend base, getCause identical to respective sentinel |
| PF-016-05 Propagate Error | Valid F fixture throws a pre-created harmless AssertionError after acceptance | Invoke, capture the escaping Error in the test, then disable throwing and invoke again | Error escapes unchanged | Same object by identity, one entry, one accepted call, zero attempted returns before control. Control adds one successful entry. Inspect invoker for absence of Error or Throwable interception, including catch and rethrow |
| PF-016-06 Identify failure without exposing content | Topic pay/v1, mandatory JSON at 12, valid `"ARG_PRIVATE_81"`, malformed `["ARG_PRIVATE_81",]`, malformed return `["OUT_PRIVATE_92",]`, injected IllegalStateException whose message contains ARG_PRIVATE_81 | Independently invoke unknown pay/v9 with valid input, v1 with missing 12, malformed input, injected throw or malformed return. Inspect framework messages and diagnostic fields. Verify markers in actual input, cause and attempted output and that the same marker check detects a deliberately contaminated control message | RES, PRE, PRE, EXE and POST respectively | Exact queried Topic in each diagnostic, position 12 for missing and malformed arguments. Neither marker in framework-generated text or fields. Original injected cause retained by identity with its own message intact. Check generation paths for automatic payload inclusion, without requiring redaction of preserved third-party exceptions |

## PF-017 — Processing side effects

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-017-01 Retain effect on throw | Empty external list, append A then throw sentinel before append B, retry would append again and succeed | Invoke once and inspect before control | EXE without rollback or retry | Sentinel by identity in chain, one entry, list exactly [A], no attempted return. Successful control traverses both appends |
| PF-017-02 Retain effect on bad return | Append A, first return `{`, subsequent return `true` | Invoke once, inspect list and attempts, then explicitly invoke again | POST leaves completed action | Before second call exactly [A], one attempt with malformed text. Only explicit second call yields [A,A], two entries and success |

## PF-018 — Direct Java invocation

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-018-01 Exercise independent Java | Plain Java caller, F, JDK 21 and foundation plus pinned JSON jars only on application classpath | In bounded isolated JVM check classpath, call execute directly, then register and invoke through framework. Inspect compiled dependencies with jdeps and Maven runtime tree | Both paths work independently | FreeMarker Configuration unavailable by class lookup, no CDI, Harmonia runtime, HCIM or interpreter dependencies, two entries total with exact input and result per call, successful process exit |
| PF-018-02 Demonstrate bypass | Permissive function with F, first malformed input `[` and result `true`, then valid input and malformed result `{` | Call execute directly then compare invoke with same fixture per pair | Direct call leaves checks to function | Direct entry once each, exact raw input and returned string, invoker adds zero entries for PRE and one for POST respectively. Use count deltas for controls |

## PF-019 — Concurrent invocation

Per vector publish one populated registry and one invoker before submission. Use four workers, four caller maps and a start gate released after all submissions. Use JSON strings `"A"` through `"D"` at 0. Inside execute increment a thread-safe global entry count first, record each ID and its map, then wait at a shared four-party barrier **before** reading the map again and forming the result. A barrier action records the four active IDs. Remove active IDs in finally. No serial lock around execute. Compare pre- and post-barrier observations by ID against independent caller expectations. Use thread-safe records and a single round.

All gate, barrier and future waits share one 30-second monotonic deadline using remaining time. Collect every future by submitted ID, including expected failure details. Fail on timeout, broken barrier, duplicate, missing ID or unexpected worker failure. In finally release the gate, cancel outstanding work, request shutdownNow and require termination within five seconds. No sleeps, scheduling predictions or throughput thresholds. Both rows require one barrier trip with exactly A–D active, four entries, one per ID, each map containing only its original pair throughout, unchanged callers and successful cleanup. Shared overlap establishes neither simultaneous parser activity nor safety under concurrent registration.

| ID and objective | Preconditions and input | Procedure | Expected outcome | Assertions and acceptance |
| --- | --- | --- | --- | --- |
| PF-019-01 Isolate shared execution | Same registered echo function for A–D | Resolve in each worker after gate, invoke and echo post-barrier value | Overlapping calls retain inputs | All resolve same instance, exact ID-to-quoted-ID results, distinct retained maps with no cross-call values |
| PF-019-02 Isolate return failure | A,C target v1 and B,D target v2 sharing barrier. Each returns quoted version plus ID, except D returns `{` | Resolve and invoke concurrently, collect outcomes | One POST leaves peers unaffected | Correct instance per task, results exactly `"v1A"`, `"v2B"`, `"v1C"`, only D has VAL after recorded malformed return, no retry. After observations use a fresh barrier and repeat all four with D corrected to `"v2D"` |

## Execution and evidence after separate authorisation

For Increment 002, follow test-driven implementation wherever practical. Retain meaningful failing-first evidence where it establishes the effectiveness of a test. Demonstrate the effectiveness of critical negative assertions through positive controls or targeted defect injection. Do not manufacture failures solely to collect evidence. All required positive controls, connected observation fixtures, independent entry counts and explicit assertions remain mandatory.

Keep JUnit tests independently runnable with `mvn test` from the root. Use Java 21, standard Maven layout and the design's accepted dependency versions. Bound any isolated JVM runs to 30 seconds and require cleanup within five seconds. Check the runtime provider identity and dependency versions. Record deviations, unexpected observations and any implementation questions for architectural review without weakening assertions.

Run `mvn -version`, `mvn -B clean test` and `mvn -B dependency:tree`. Preserve clean Surefire XML before repeating PF-019 in separate Maven runs. Cross-check method names, displayed IDs, parameter indices and all controls. Report repeats separately. Only after execution create the Test Report under `documentation/test-reports/` with environment, commands, dependency resolution, per-vector evidence, failures, errors, skips and these separate totals.

| Population | Required reconciliation |
| --- | --- |
| Increment 001 regression | Unchanged 14 groups, 34 vectors and all 38 accepted cases, including three cases each for TF-004-01 and TF-006-02 |
| Increment 002 verification | All 19 groups and 55 PF vectors above, list actual executable case count N including parameter expansions |
| Combined clean run | 89 vectors across 33 groups, 38 + N cases, every expected case present once, no failures, errors or skips |

A green build alone cannot establish coverage. Reconcile the accepted regression semantics with source, preserve evidence of the negative controls and concurrency overlap, and explain every discrepancy. Codex independently reviews implementation and reproduces execution. Mark Hunter decides acceptance and any subsequent authorisation.
