# Increment 002 — Candidate 003 final verification

## Solution Architect decision — 16 December 2026

**Mark Hunter, Solution Architect, accepted Candidate 003 and formally closed F1–F5 for Increment 002.** He acknowledged and accepted the reviewer session separation limitation documented below. No further review cycle is required. The decision does not establish production suitability for Harmonia integration or authorise Increment 003 implementation. The original verification recommendation and assessment follow unchanged.

**Recommendation — ACCEPT** · 16 December 2026 · For Mark Hunter, Solution Architect

All 39 previously PARTIAL vectors now meet the accepted criteria. The other 16 remain MET. I found no remaining mandatory deficiency. All 93 clean cases passed, as did three separate PF-019 repetitions. This recommendation leaves acceptance and any subsequent authorisation to Mark Hunter.

**Review provenance.** The assignment attributes Candidate 003 corrective implementation to a different Codex session. The implementation exchange is visible in this conversation, so I cannot independently attest to session separation. Codex performed both activities. This review independently reproduced the execution and checked the submitted source against the plan. It makes no claim of review by a different implementation agent.

## Candidate and scope

I verified origin `mark-hunter/harmonia-freemarker-poc`, branch `feature/002-processing-function-foundation` and HEAD `0546d1dc9fdeabf7f149388e901c3c4c1ae301ae`. The index matched HEAD. The pre-existing README, concept and POM edits and untracked 002 sources and documents were present. HEAD alone cannot reconstruct the submission.

I used [AGENTS.md](../../AGENTS.md), the [accepted design](../design/processing-function-foundation.md), [Test Plan](../test-plans/002-processing-function-foundation.md), [Test Report](002-processing-function-foundation.md), [first review](002-processing-function-foundation-review.md), [Candidate 002 review](002-processing-function-foundation-candidate-002-review.md) and [correction matrix](002-processing-function-foundation-correction-matrix.md). I applied the plan's shared rules and each row to the actual fixtures, control flow and assertions. The prior review supplies the starting dispositions.

Both archives were available under `/tmp/harmonia-003-1000/` and passed their SHA256SUMS checks. I extracted fresh copies, compared the complete trees and recomputed each processing fingerprint from the 40 sorted repository-relative Java file hashes.

| Archive | Archive SHA-256 | Processing Java SHA-256 |
| --- | --- | --- |
| 002.tar | `fcd5ce09c86e2a058c1f4b5bab2488ec5e1262014c01a25c4f0d31a01561b9ed` | `10d7d2b87785232282c8f4cfa60ac6e3bf09cfd7c898bd47ddd59c2c7416b812` |
| 003.tar | `5111b63164dba3a88de473d102e2d55c9a4d307db78abaf03ae6d98b6c662d50` | `b52b7825ecba30efefa92c535e5043331e74e7910d520580d42e2315a3cb96ac` |

The working source, documentation, POM, README and instructions matched the 003 extraction before this report. Of 76 files per archive, only 19 processing test sources, the Test Report and the correction matrix differed. The prior matrix and prior report body remain intact. Both independent reviews are byte-identical. The 15 main sources, including every public contract, the accepted design and plan, Maven configuration and all 001 sources, resources and historical evidence are unchanged. Tracked source, plans and test reports also matched HEAD. No change warrants reopening architectural assessment.

## Independent execution

Ubuntu OpenJDK 21.0.13.1, Maven 3.9.12, Linux amd64, UTF-8. Maven compiled 15 main and 46 test sources at release 21. Surefire 3.5.6 completed the clean run at 21:22:21 +11:00. All requested Maven commands succeeded.

```bash
find src -path '*/processing/*.java' | LC_ALL=C sort | xargs sha256sum | sha256sum
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
mvn -version
mvn -B clean test
# Copied target/surefire-reports to the review's clean-reports directory
mvn -B dependency:tree
mvn -B dependency:tree -Dscope=runtime
# Three separate Maven processes
mvn -B -Dtest=Pf019ConcurrentInvocationTest test
```

| Clean population | Groups | Vectors | Passed / executed | Failures / errors / skips |
| --- | ---: | ---: | ---: | ---: |
| Increment 001 | 14 | 34 | 38 / 38 | 0 / 0 / 0 |
| Increment 002 | 19 | 55 | 55 / 55 | 0 / 0 / 0 |
| Combined | 33 | 89 | 93 / 93 | 0 / 0 / 0 |

I reconciled all 33 saved suite XML files with both plans, display IDs, method names and parameter indices. TF-004-01 indices 1–3 cover −1, 0 and 1 with low, zero and high. TF-006-02 indices 1–3 cover absent parent, null leaf and present Ada. Every other ID ran once. The 001 regression semantics are preserved by the unchanged sources and resources. PF variants and controls execute inside the methods. The individual assessments below account for them separately from JUnit totals.

The fresh evidence directory is `/tmp/pf003-review.7wHrMSeD/`. It contains extracted candidates, file manifests, differences, Maven logs, preserved clean reports, repeat XML, the method reconciliation, `audit.py`, child outputs and jdeps output. Temporary files may expire.

## Blocking findings

| Finding | Disposition | Decisive evidence |
| --- | --- | --- |
| F1 Shared observations and controls | CLOSE | First-action counts, registration checks, copied traversal, identity, same-route controls and changing mutation controls address the prior omissions. |
| F2 Individual vector conformance | CLOSE | The restored two-version, snapshot, JSON null, diagnostic, effect and direct-call experiments meet the stated objectives. All 55 dispositions follow. |
| F3 XML and lifecycle | CLOSE | Child trials now compare full caller and received data and recover on each failing fixture. Interception, document coverage and bounded reaping remain effective. |
| F4 Concurrency | CLOSE | Both implementations share one atomic first-action counter. The D diagnostic check uses the actual attempted payload. Overlap, isolation, correction and cleanup passed. |
| F5 Registration diagnostics | REMAINS CLOSED | Unchanged registry and passing context, state and getter-cause checks provide no contradictory evidence. |

### What the observations establish

[RecordingFunction lines 43–98](../../src/test/java/net/fhirfactory/harmonia/processing/RecordingFunction.java#L43) uses the same atomic object for local and global counts on an ordinary fixture. The versioned pair shares a separate global counter incremented before either local counter or argument access. Entry copies, acceptance, post-hook copies, effects and attempted returns are distinct. A null map is recorded distinctly and rejected. A returned Java null creates an Attempt, while a throw creates none.

[Fixtures lines 50–165](../../src/test/java/net/fhirfactory/harmonia/processing/Fixtures.java#L50) copies pairs in encounter order, including null keys and values. Registration is measured before request baselines. The success helper measures a fresh caller image, exact ordered observations, acceptance, attempt and receipt. I also credited equivalent local checks. A monotonic zero total covers all intervening directory operations. Zero first-action entries exclude downstream effects on these fixtures. Each map edit runs on a fresh populated copy before the target. The changed copy, actual rejection and after-image are checked outside the hook. The replacement differs from the original on each exercised target.

I traced [the invoker](../../src/main/java/net/fhirfactory/harmonia/processing/DefaultProcessingFunctionInvoker.java#L25) through resolution, retained definition lookup, one caller traversal into a no-argument TreeMap, contract checks, syntax checks and execution on the same unmodifiable snapshot. Individual puts avoid comparator inheritance. There is no caller reread. Validation precedes return delivery. The execution catch covers runtime exceptions only. The framework exception classes add no payload fields. Framework text uses identity, position, format and fixed details. Preserved causes may still contain private information.

### XML and process checks

I separately launched [XmlTargetProbe](../../src/test/java/net/fhirfactory/harmonia/processing/XmlTargetProbe.java#L104) in input-dtd, input-hints and output modes. Each ran with its own probe bytecode, main classes and the two JSON jars. All three exited successfully with calibration observed. Bare DOCTYPE, external DTD, internal declaration, external general entity and external parameter entity yielded five PRE and five POST failures. Each rejected fixture then completed its own plain-root recovery. The original standalone plain roots and both hint types on both paths succeeded.

For each complete matrix execution the child assertions require 20 locally refused positive controls across ten external trials, zero intervening opens of the exact target and one permissive calibration per child. These counts follow from the checked deltas. I inspected the [actual parser path](../../src/main/java/net/fhirfactory/harmonia/processing/RepresentationValidator.java#L90) for namespace awareness, disabled validation and XInclude, secure processing, empty external access, disabled external entities and DTD loading, DOCTYPE prohibition, rejecting resolver and no fallback. The evidence applies to the listed documents and tested JDK.

[ChildJvm lines 45–94](../../src/test/java/net/fhirfactory/harmonia/processing/ChildJvm.java#L45) applies one 30-second deadline per command and one five-second cleanup budget, with termination escalation, final wait, liveness and exit checks. All maintained children completed normally. The review reruns also bounded each command at 30 seconds with five seconds for cleanup. No timeout or forced termination occurred.

### Java independence and concurrency

The runtime tree contains only Jakarta JSON API 2.1.3 and Eclipse Parsson 1.1.9. FreeMarker 2.3.35 and Jupiter 5.14.5 are test scoped. I separately ran [IndependentJavaCaller](../../src/test/java/net/fhirfactory/harmonia/processing/IndependentJavaCaller.java#L18) with only its own bytecode, main classes and those two jars. It reported org.eclipse.parsson.JsonProviderImpl, absent FreeMarker and CDI, two entries and two acceptances. Each path observed [0=7] and returned true. The maintained test checks the compiled processing package. My whole-main `jdeps --multi-release 21 --class-path "$jars" target/classes` showed only java.base, java.xml and the JSON API, with no unresolved or external interpreter, CDI, Harmonia runtime or HCIM dependencies.

All three separate PF-019 runs passed both IDs with zero failures, errors or skips. Suite times were 0.104, 0.094 and 0.108 seconds. Including clean execution this gives 12 rounds and 48 worker outcomes. [PF-019](../../src/test/java/net/fhirfactory/harmonia/processing/Pf019ConcurrentInvocationTest.java#L86) associates outcomes with submitted IDs. Four entries and the four-party barrier action observing exactly A–D establish one trip per round. The active set is cleared in finally. No recorder lock spans the barrier. Gate, barrier and futures consume one 30-second monotonic deadline per round. Cancellation and shutdown check termination within five seconds. These results concern overlap in execute with published registrations. They do not establish simultaneous parsing or concurrent registration safety.

## Individual vector dispositions

Each link goes to the tested method. The 002 column records the prior review. MET in 003 includes the applicable shared controls above. PRE denotes validation before entry, POST validation after one accepted entry and the specified attempt.

| Vector and source | 002 | 003 | Evidence assessed |
| --- | --- | --- | --- |
| [PF-001-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf001TopicSemanticsTest.java#L19) | MET | MET | Distinct String objects preserve spaces, symmetric equality, hash and interchangeable lookup. Four changed spellings miss. |
| [PF-001-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf001TopicSemanticsTest.java#L40) | MET | MET | Five null, empty or whitespace variants fail construction independently. A one-character name succeeds. |
| [PF-002-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf002ParameterDefinitionTest.java#L17) | MET | MET | Both parameter records preserve all five fields, including the optional padded XML name. The enum has exactly two values. |
| [PF-002-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf002ParameterDefinitionTest.java#L38) | MET | MET | Each of four absent references plus empty and blank names fails independently. Complete P succeeds. |
| [PF-003-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf003ReturnDefinitionTest.java#L16) | MET | MET | JSON and XML records retain decision and DecisionShape, with distinct format and record equality outcomes. |
| [PF-003-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf003ReturnDefinitionTest.java#L31) | MET | MET | Each absent return reference fails construction with the other fields prepared. Complete R succeeds. |
| [PF-004-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf004FunctionDefinitionTest.java#L21) | PARTIAL | MET | Replacement precedes insertion and clear. The source changes at every step while the full definition stays equal to F. Four calibrated accessor edits fail. Component and field checks exclude executable references. |
| [PF-004-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf004FunctionDefinitionTest.java#L52) | MET | MET | Exact duplicate rejected. Case and padding controls preserve both names and positions. |
| [PF-004-03](../../src/test/java/net/fhirfactory/harmonia/processing/Pf004FunctionDefinitionTest.java#L72) | MET | MET | Nine invalid constructions isolate absent fields, empty or blank description and bad map entries. Position zero succeeds. |
| [PF-004-04](../../src/test/java/net/fhirfactory/harmonia/processing/Pf004FunctionDefinitionTest.java#L104) | MET | MET | Empty and sparse 0/10 maps retain exactly their declarations and R. |
| [PF-005-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf005FunctionIdentityTest.java#L15) | MET | MET | Both interface references return the supplied definitions and distinct v1/v2 names. The default method delegates to the definition. |
| [PF-006-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf006FunctionRegistrationTest.java#L20) | MET | MET | Empty to singleton publication preserves both identities without execution. The separate direct rejection records one entry and zero acceptances. |
| [PF-006-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf006FunctionRegistrationTest.java#L37) | PARTIAL | MET | Both duplicate trials capture the original executable, names and definition before rejection, check pay/v1 and preserve identity with no entries. |
| [PF-006-03](../../src/test/java/net/fhirfactory/harmonia/processing/Pf006FunctionRegistrationTest.java#L62) | PARTIAL | MET | The four required invalid candidates and a throwing getter each leave v1 intact. All candidate implementations count entry first. Even after a valid v2 lookup, all totals are zero. |
| [PF-007-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf007FunctionResolutionTest.java#L19) | MET | MET | Reverse registration followed by fresh equal Topics retrieves each executable and definition by identity. Neither executes. |
| [PF-007-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf007FunctionResolutionTest.java#L39) | PARTIAL | MET | Both versions are present for all five queries. Ten resolution failures cover both APIs, with available context, unchanged names, exact v1 and v2 controls and zero entries. |
| [PF-008-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf008FunctionDiscoveryTest.java#L17) | PARTIAL | MET | Discovery exposes F and agrees with the resolved supplier. Replacement uses a distinct XML parameter. All four edits fail without changing the map. |
| [PF-008-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf008FunctionDiscoveryTest.java#L34) | PARTIAL | MET | Both snapshots are tested against explicit sets. Adding v3, removing v1 and positioned removal change mutable controls. Old, new and live names stay correct and both implementations stay idle. |
| [PF-008-03](../../src/test/java/net/fhirfactory/harmonia/processing/Pf008FunctionDiscoveryTest.java#L54) | PARTIAL | MET | The initial direct read advances from zero and registration advances again. Two reads either side of v2 registration reuse F without supplier reads. Resolution and final direct checks agree. No execution. |
| [PF-009-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf009ParameterOrderingTest.java#L24) | MET | MET | Two observed descending callers and a HashMap deliver exactly 0→0, 2→20, 10→100. All three input traversals survive. Source establishes natural order. |
| [PF-009-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf009ParameterOrderingTest.java#L67) | PARTIAL | MET | One accepted 0→7 call captures four edit outcomes. The retained reference stays at 7 after caller replacement, addition and clear, then rejects all four edits again. |
| [PF-009-03](../../src/test/java/net/fhirfactory/harmonia/processing/Pf009ParameterOrderingTest.java#L95) | PARTIAL | MET | The caller matches its image before deliberate edits and ends at 10→5. Ordered 0→7, 10→9 survives inside and on the retained map, including both probe sets. Malformed 10 gives PRE with JSON cause and exact recovery. |
| [PF-010-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf010ParameterValidationTest.java#L29) | PARTIAL | MET | Zero after registration precedes both successes. Full 7,8,9 and sparse 0→7, 2→9 are observed without a middle placeholder. |
| [PF-010-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf010ParameterValidationTest.java#L60) | PARTIAL | MET | Zero after registration. Separate omissions at 0 and 2 give position-specific PRE. Restoring the missing key recovers the full ordered triple each time. |
| [PF-010-03](../../src/test/java/net/fhirfactory/harmonia/processing/Pf010ParameterValidationTest.java#L97) | PARTIAL | MET | The extra 3, −1 and null keys are present with value 7. Each PRE checks binding and caller. Removing only the extra key restores exact ordered delivery. |
| [PF-010-04](../../src/test/java/net/fhirfactory/harmonia/processing/Pf010ParameterValidationTest.java#L128) | PARTIAL | MET | Present Java null at mandatory 0 and optional 1 fails before entry. Each control compares all three pairs, including literal JSON null at the affected key, and its own caller image. |
| [PF-010-05](../../src/test/java/net/fhirfactory/harmonia/processing/Pf010ParameterValidationTest.java#L165) | PARTIAL | MET | All definitions use pay/v1. Empty, absent, empty yields success, PRE, success for zero and optional parameters. Mandatory empty fails before corrected 0→7. Empty observations exclude a null argument. |
| [PF-011-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf011JsonRepresentationTest.java#L25) | PARTIAL | MET | Registration is measured before seven roots. Quotes, Unicode, exponent spelling, both booleans and literal null survive exact comparison. |
| [PF-011-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf011JsonRepresentationTest.java#L51) | PARTIAL | MET | Eight malformed inputs each retain a JSON parser cause with zero entries and correct binding. Each recovery observes exactly 0→true and receives true. |
| [PF-011-03](../../src/test/java/net/fhirfactory/harmonia/processing/Pf011JsonRepresentationTest.java#L80) | PARTIAL | MET | Each of six suffix failures verifies the registered recorder. All 24 prefix and whitespace combinations retain the exact final character and individual count deltas. |
| [PF-012-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf012XmlRepresentationTest.java#L26) | PARTIAL | MET | Each registration is idle before its XML request. Both full texts survive, including the declaration, quotes and entity spelling. Both return JSON true. |
| [PF-012-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf012XmlRepresentationTest.java#L53) | PARTIAL | MET | Seven invalid documents give SAX causes and PRE. Every bound-prefix control reaches the same function as the sole exact pair. |
| [PF-012-03](../../src/test/java/net/fhirfactory/harmonia/processing/Pf012XmlRepresentationTest.java#L84) | PARTIAL | MET | Five DTD forms fail before entry. The child checks caller, identity, cause and document exclusion, then succeeds on the same binding with a plain root. Three external targets are bracketed. |
| [PF-012-04](../../src/test/java/net/fhirfactory/harmonia/processing/Pf012XmlRepresentationTest.java#L97) | PARTIAL | MET | Both inert hints arrive as complete singleton pairs. The child compares callers, attempts and results and checks both target intervals. |
| [PF-012-05](../../src/test/java/net/fhirfactory/harmonia/processing/Pf012XmlRepresentationTest.java#L107) | PARTIAL | MET | Counted successes echo the exact prefix, quotes, CDATA, five named entities and both numeric references. Removing only the binding gives SAX PRE. Restoration has a fresh caller image. |
| [PF-013-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf013MixedRepresentationTest.java#L27) | PARTIAL | MET | Idle registration and descending caller precede ordered JSON and XML delivery. Padding, escapes and quotes survive, with exact XML receipt. |
| [PF-013-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf013MixedRepresentationTest.java#L57) | PARTIAL | MET | Both single substitutions and the swap start in 1,0 order. PRE identifies 0,1,0 with matching parser types. Each recovery observes the original strings in 0,1 order and returns the expected XML. |
| [PF-014-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf014SuccessfulInvocationTest.java#L19) | PARTIAL | MET | Delegated resolution and definition lookup precede entry. Four recorded edits include 7→8. The paid attempt precedes exact receipt and v2 stays idle. |
| [PF-014-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf014SuccessfulInvocationTest.java#L66) | MET | MET | Quoted unknown reaches the function once. One recorded decline, false attempt and false receipt establish successful business refusal. |
| [PF-015-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf015ReturnValidationTest.java#L20) | PARTIAL | MET | Both registrations are idle before eight JSON and two XML results. Attempt and receipt agree character for character for each 0→7 request. |
| [PF-015-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf015ReturnValidationTest.java#L69) | PARTIAL | MET | Four POST trials distinguish an attempted Java null from no attempt. Empty strings retain the matching JSON or SAX cause. Each replacement succeeds on exact default input. |
| [PF-015-03](../../src/test/java/net/fhirfactory/harmonia/processing/Pf015ReturnValidationTest.java#L110) | PARTIAL | MET | Each of four JSON and four XML negatives has one accepted entry, exact attempt and matching parser cause. Eight same-route controls verify default arguments and valid declared results. |
| [PF-015-04](../../src/test/java/net/fhirfactory/harmonia/processing/Pf015ReturnValidationTest.java#L154) | PARTIAL | MET | All five DTD outputs fail after one accepted 0→7 call with the exact attempted document. Each fixture then succeeds with a plain root. Both hint returns survive unchanged under interception. |
| [PF-016-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf016FailurePropagationTest.java#L22) | PARTIAL | MET | The same bracket input has separate images for v9 resolution failure and v1 JSON PRE. Both leave zero entries. Corrected v1 delivers 0→7. |
| [PF-016-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf016FailurePropagationTest.java#L52) | PARTIAL | MET | JSON and XML malformed texts are exercised at both boundaries. Mutable caller images, PRE identity, phase counts, public causes and four exact successful controls distinguish the paths. |
| [PF-016-03](../../src/test/java/net/fhirfactory/harmonia/processing/Pf016FailurePropagationTest.java#L108) | PARTIAL | MET | Four pre-created throws follow acceptance without an attempt. Existing execution failure escapes unchanged. The other three are direct causes. Every caller survives and every disabled injection recovers. |
| [PF-016-04](../../src/test/java/net/fhirfactory/harmonia/processing/Pf016FailurePropagationTest.java#L148) | MET | MET | Four direct superclass relationships and four distinct cause identities match the hierarchy. |
| [PF-016-05](../../src/test/java/net/fhirfactory/harmonia/processing/Pf016FailurePropagationTest.java#L171) | PARTIAL | MET | The same AssertionError escapes after one acceptance and no return attempt. The caller survives and the disabled fixture succeeds on 0→7. Source contains no Error or Throwable catch. |
| [PF-016-06](../../src/test/java/net/fhirfactory/harmonia/processing/Pf016FailurePropagationTest.java#L198) | PARTIAL | MET | All five framework messages exclude both markers. Both PRE cases identify position 12 and the binding. Five successes deliver the exact quoted marker. Injected cause and message, malformed attempt and two contaminated controls are checked. |
| [PF-017-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf017ProcessingSideEffectsTest.java#L20) | PARTIAL | MET | One unchanged callback can succeed on retry. The first call leaves only A, the original sentinel as cause and no return attempt. Only the explicit default-input control yields A,A,B. |
| [PF-017-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf017ProcessingSideEffectsTest.java#L53) | PARTIAL | MET | One callback first appends A and returns an opening brace. POST retains the JSON cause and excludes the brace. Only the second call yields A,A and true. Both caller images survive. |
| [PF-018-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf018DirectJavaInvocationTest.java#L21) | PARTIAL | MET | The child compares copied pairs, callers, acceptances, attempts and true results at one and two entries, with the count still one after registration and resolution. Classpath checks passed. |
| [PF-018-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf018DirectJavaInvocationTest.java#L52) | PARTIAL | MET | Direct bracket input succeeds, mediated PRE adds no entry and a valid control succeeds before output changes. Direct brace return and mediated POST have separate default caller checks. Both parser causes and final recovery are observed. |
| [PF-019-01](../../src/test/java/net/fhirfactory/harmonia/processing/Pf019ConcurrentInvocationTest.java#L34) | MET | MET | One echo registration serves four workers. Distinct retained maps, active IDs, pre/post pairs, attempts, quoted results and unchanged callers account for all four calls. |
| [PF-019-02](../../src/test/java/net/fhirfactory/harmonia/processing/Pf019ConcurrentInvocationTest.java#L86) | PARTIAL | MET | Both versions increment the same first-action counter. Totals are 0, 4 and 8. Only D fails after its recorded brace, with JSON cause and exclusion of brace and quoted D. The fresh round includes exact quoted v2D. |

## Remaining issues and readiness

**Mandatory deficiencies** — None identified against the accepted plan.

**Optional improvement** — Some internal variants, including the two Java-null positions in PF-010-04, could include a position label on the exception assertion to simplify failure triage. The distinct inputs, positions and recovered pairs are already verified. This warrants no corrective cycle.

**Increment 003 readiness** — The demonstrated Java boundary is suitable for consideration as the basis for subsequent sequential calls. No verification blocker remains for that decision. Mark Hunter retains acceptance and separate authorisation of any further work. This review changed only this report and did not commence Increment 003.
