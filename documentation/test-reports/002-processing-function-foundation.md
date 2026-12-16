# Increment 002 — ProcessingFunction Foundation

## Solution Architect decision — 16 December 2026

**Mark Hunter, Solution Architect, formally accepted Candidate 003 of Increment 002 and closed F1–F5.** The implementation conforms to D1–D6 and preserves the accepted public ProcessingFunction contracts. All 55 vectors in 19 groups met the Test Plan. All 38 Increment 001 regressions and 55 Increment 002 cases passed, with no failures, errors or skips. XML security, architectural independence and concurrent invocation verification succeeded.

The [final verification report](002-processing-function-foundation-candidate-003-review.md) recommended ACCEPT. Mark acknowledged and accepted the limitation on verifying reviewer session separation. No further review cycle is required. Acceptance covers this increment only and does not establish production suitability for Harmonia integration. The submissions and recommendations below retain their original status at the time of writing.

### Retained candidate evidence

The verified archives and `SHA256SUMS` are stored outside Git in `../harmonia-freemarker-poc-evidence/increment-002/` relative to the repository root on the development host. Both copies matched their originals byte for byte and passed `sha256sum -c SHA256SUMS` in that directory. These paths supersede the temporary locations in the historical records. The Candidate 003 archive predates the final review and acceptance entries. Its processing sources match the accepted working tree exactly.

| Archive | Archive SHA-256 | Processing Java SHA-256 |
| --- | --- | --- |
| `002.tar` | `fcd5ce09c86e2a058c1f4b5bab2488ec5e1262014c01a25c4f0d31a01561b9ed` | `10d7d2b87785232282c8f4cfa60ac6e3bf09cfd7c898bd47ddd59c2c7416b812` |
| `003.tar` | `5111b63164dba3a88de473d102e2d55c9a4d307db78abaf03ae6d98b6c662d50` | `b52b7825ecba30efefa92c535e5043331e74e7910d520580d42e2315a3cb96ac` |

A reproducible Candidate 001 source snapshot is unavailable. Its submission and review remain historical evidence. No reconstruction was attempted.

## Candidate 003 — Corrective implementation and self-verification

**16 December 2026 · Submitted for independent verification by a separate Codex session.** I recommend closing the remaining F1–F4 verification gaps. F5 remains closed under the [Candidate 002 review](002-processing-function-foundation-candidate-002-review.md). No main-source defect surfaced. Mark Hunter retains acceptance and further authorisation.

The [correction matrix](002-processing-function-foundation-correction-matrix.md) maps each of the 39 previously PARTIAL vectors to its deficiency, executable method, assertions, outcome and recommendation. All 16 previously MET vectors passed. This section supersedes earlier verification claims for the current candidate. Both previous submissions and the [first review](002-processing-function-foundation-review.md) remain available.

### Reproduction and change boundary

Verified origin `mark-hunter/harmonia-freemarker-poc`, branch `feature/002-processing-function-foundation` and HEAD `0546d1dc9fdeabf7f149388e901c3c4c1ae301ae`. The index matched HEAD. README, the processing concept and pom.xml already had unstaged edits. The 002 documents and processing Java trees were untracked. Reconstruct from a snapshot because HEAD alone lacks these files.

Session evidence is under `/tmp/harmonia-003-1000/`. The tar files include src, pom.xml, documentation, README.md and AGENTS.md with repository-relative paths. Extract each into its own empty directory. Temporary storage may expire. The archive checksums are in `SHA256SUMS`.

| Snapshot | Processing Java SHA-256 over 40 path and hash lines |
| --- | --- |
| `002.tar` before editing, matched the submitted baseline | `10d7d2b87785232282c8f4cfa60ac6e3bf09cfd7c898bd47ddd59c2c7416b812` |
| `003.tar` submitted for review | `b52b7825ecba30efefa92c535e5043331e74e7910d520580d42e2315a3cb96ac` |

Compared with the extracted baseline, the changes cover 19 processing test Java files and these two evidence documents. All 15 main sources, Increment 001, dependencies, design, Test Plan and both reviews remain unchanged. No Git publication or transition took place.

Maven 3.9.12 defaulted to Java 25. I selected Ubuntu OpenJDK 21.0.13.1 on Linux amd64, locale en and UTF-8. The clean run used release 21, 15 main and 46 test sources, Surefire 3.5.6 and Jupiter. It finished at 21:09:56 +11:00. The existing unchecked warning in Increment 001 SubtractMethod remains.

```bash
find src -path '*/processing/*.java' | LC_ALL=C sort | xargs sha256sum | sha256sum
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
mvn -version
mvn -B clean test
# Saved target/surefire-reports as clean-xml before focused repetitions
mvn -B dependency:tree
mvn -B dependency:tree -Dscope=runtime
# Five separate processes, saving each XML
mvn -B -Dtest=Pf019ConcurrentInvocationTest test
```

### Execution reconciliation

| Clean population | Groups | Vectors | Passed / run | Failures / errors / skips |
| --- | ---: | ---: | ---: | ---: |
| Increment 001 | 14 | 34 | 38 / 38 | 0 / 0 / 0 |
| Increment 002 | 19 | 55 | 55 / 55 | 0 / 0 / 0 |
| Combined | 33 | 89 | 93 / 93 | 0 / 0 / 0 |

The saved `reconcile.py` checks plan IDs, source methods and display IDs, Java version, case uniqueness, indices and repeat membership against `clean-xml` and `repeat1.xml` through `repeat5.xml`. The listing is in `cases`. TF-004-01 indices 1–3 cover −1, 0 and 1 yielding low, zero and high. TF-006-02 indices 1–3 cover absent parent, null leaf and present Ada. Every other ID ran once. TF-010-02 retains two lookups A and Z and output `8/none`. Unchanged regression sources and resources preserve the accepted 001 controls. Internal PF variants run within 55 methods.

Focused JDK 21 runs used `mvn -B -Dtest=... test` with the corresponding comma-separated PfNNN* selectors. These runs overlap and precede final consolidation of the shared cause checks and counter observations. The clean run above covers the submitted source.

| Session log | Focus and disposition | Passed |
| --- | --- | ---: |
| g4-8-9-14-19 | Shared mutation controls and consuming groups | 14/14 |
| g6-7-8-9-10 | Registration, lookup, ownership and positional contracts | 16/16 |
| g11-12-13-15 | Representation, isolated XML and result controls | 14/14 |
| g16-17 | Failure phases, diagnostics and retained effects | 8/8 |
| g18-19 | Independent caller, bypass and overlap | 4/4 |

### Source and control reconciliation

- **F1 and F2.** The separate direct rejection records one entry and no acceptance. The recorder keeps a null observation distinct from an empty list. Each calibrated map operation changes a mutable copy. Execution hooks capture exceptions and ordered contents for later checks. PF-016-06 detects separately contaminated argument and output messages, checks both markers in all five framework diagnostics and preserves the injected cause. The four exception classes declare no additional diagnostic fields. These are positive and negative controls against the frozen implementation. No artificial failing build or main-source injection was used.
- **D1–D3.** Source and tests retain exact Topic equality and hashing, four unequal lookup variants, five rejected names, complete P and R and their six and three invalid variants. Definition checks include duplicate and two distinct names, nine invalid constructions, empty and sparse positions and defensive ownership. ProcessingFunction.getFunctionName delegates to the definition. InMemoryProcessingFunctionRegistry stores the validated pair with putIfAbsent and uses it for exact resolution and discovery. The two-version trials, read counters and failed-registration controls exercise that storage.
- **D5 and D6.** DefaultProcessingFunctionInvoker lines 25–104 resolve before argument access. A no-argument TreeMap receives individual puts on one caller traversal, so no SortedMap comparator is inherited. The same unmodifiable local passes through contract checks, ordered syntax validation and the sole execute call without rereading the caller. Result validation precedes delivery. Only execution is translated, with no Error or Throwable catch. Fixed framework text uses Topic, applicable position and format. Preserved causes can contain private data. The source trace supplements PF-009, PF-014 and PF-016. The two descending traversals and HashMap deliver 0, 2, 10 in order. The paid result, idle decoy and recorded decline retain their separate controls.
- **Representation.** RepresentationValidator consumes JSON through exhaustion. Seven roots, eight malformed inputs, six suffix failures and 24 whitespace controls passed. The mixed contract retains the original padded JSON escape and XML spelling. Results cover eight valid JSON and two valid XML strings, four Java-null or empty cases and eight malformed or wrong-format cases with individual recoveries. The matrix details the position, phase and effect controls.

### XML, process lifecycle and classpath

**F3 and D4.** The JDK default builder path enables namespaces and secure processing, disables validation, XInclude, external entities and DTD loading, prohibits DOCTYPE and clears external DTD and schema access before builder creation. It attaches no schema, installs the rejecting resolver and throwing handler and has no permissive fallback. This is source inspection. No configuration failure was injected.

Each clean XML child calibrated the refusing HTTP handler once. The five DTD forms failed PRE on input and POST on output with SAX causes and ten same-fixture plain-root recoveries. The two original standalone roots also passed. Both hints succeeded exactly on each path. Targets d, e, p, i and s on both paths account for ten bracketed trials with 20 required control refusals and zero intervening opens of the respective target. These figures follow from the individual counter assertions. They apply to this JDK and these documents. The seven malformed XML cases and lexical echo, unbound prefix and restoration passed separately.

ChildJvm.runCommand and terminateAndReap retain the shared 30-second process deadline and one five-second cleanup budget. Exit, final wait and liveness checks passed for the three XML modes, independent caller and jdeps. No timeout or forced termination was observed. A separate scratch replay through the same helper saved child outputs and whole-main jdeps output in `replay` using `Replay.java`.

The runtime tree contains Jakarta JSON API 2.1.3 and Parsson 1.1.9 only. FreeMarker 2.3.35 and Jupiter 5.14.5 remain test scoped. The caller child loaded only its probe classes, main classes and the two jars on the application classpath. It found org.eclipse.parsson.JsonProviderImpl, failed to load FreeMarker Configuration and CDI as required, and observed [0=7] and true independently on both paths, two entries and two acceptances. With the two JSON jars supplied, `jdeps --multi-release 21` on target/classes reported only java.base, java.xml and the Jakarta JSON API. No unresolved references or external interpreter, CDI, Harmonia runtime or HCIM dependencies appeared.

### Separate concurrency evidence

**F4.** Five additional Maven processes each passed both PF-019 methods with zero failures, errors or skips. Suite times were 0.097, 0.152, 0.107, 0.100 and 0.109 seconds. The clean run and these repetitions cover 18 four-party rounds and 72 outcomes, excluding development runs. Each execution checked one shared echo round, a split round with only D failing after its brace attempt and a fresh corrected round on the same registrations. The global counter across both versions read zero, four and eight. The gate, barrier, future collection, active-ID observations, caller copies, cancellation and verified executor termination remained bounded by the existing 30-second round and five-second cleanup budgets. Overlap inside execute establishes neither simultaneous parser activity nor safety under concurrent registration.

## Candidate 002 — Corrective implementation and verification

**Disposition:** submitted for independent Codex review after corrective verification. This report does not claim independent acceptance or Solution Architect acceptance. The five blocking findings were accepted for correction; the accepted design, D1–D6, technology selections and Test Plan remain unchanged. Candidate 001's historical report and results are preserved below.

### Baseline and integrity controls

- Repository: `harmonia-freemarker-poc`; branch: `feature/002-processing-function-foundation`; HEAD and accepted baseline: `0546d1dc9fdeabf7f149388e901c3c4c1ae301ae`.
- The pre-existing `README.md`, `pom.xml`, `documentation/design/processing-concept.md`, accepted design/Test Plan and Candidate 001 review were preserved. The independent review was not modified.
- The Git index is empty. No staging, commit, push, merge, tag, branch operation or acceptance record was made. Existing modified/untracked files remain present.

### Corrective work packages

| Work package | Completion and evidence |
|---|---|
| 1 — Shared observation fixtures | `Fixtures` now uses default F/P/R and mutable `{0→7}` input; encounter-ordered copied pairs and caller before-images; four calibrated immutable-map probes; diagnostic/payload checks; independent rejection calibration. `RecordingFunction` increments entry first and separately records observed/accepted arguments, retained map references, effects, attempted returns (including null), return-to-input observations and hooks. |
| 2 — Individual vector conformance | All 55 stable PF vectors have dedicated methods and per-vector input/control assertions. Substituted PF-016-02/-04/-05, PF-017-01/-02, PF-018-02 and PF-019-01/-02 objectives were restored. Per-vector review reconciliation and outcomes are in `002-processing-function-foundation-correction-matrix.md`. |
| 3 — XML and child lifecycle | PF-012-03/-04 and PF-015-04 use isolated `XmlTargetProbe` child JVMs. Each child calibrates a permissive parser, installs a refusing exact-URL HTTP handler before validation, executes the framework route, verifies zero intervening opens, and runs before/after controls. `ChildJvm` redirects output to files, uses a 30-second monotonic deadline and one five-second cleanup budget, then verifies wait/exit state. |
| 4 — Concurrent invocation | PF-019-01 exercises four A–D echo calls through one function. PF-019-02 overlaps A/C on v1 and B/D on v2, isolates D's malformed return, then runs a fresh corrected round. One 30-second deadline covers each gate/barrier/future round; cleanup releases/cancels workers, shuts down and verifies termination in five seconds. |
| 5 — Diagnostics and housekeeping | Registration failures include a known definition Topic; name disagreements identify both Topics; causes are preserved without copying cause text. Rejected registrations preserve the directory. Removed the duplicate parser-for-tests configuration, replaced deprecated URL-string construction with `URI.toURL`, qualified registry concurrency documentation, and completed relevant JavaDoc/labels. |

### Main-source changes and rationale

- `InMemoryProcessingFunctionRegistry.register` now retains the available definition Topic in subsequent identity failures, reports both known identities on disagreement, and keeps cause messages out of framework diagnostics. Existing contracts and registry behavior are otherwise preserved.
- `RepresentationValidator` no longer contains an unused duplicate XML parser configuration. The actual validation path and required secure JAXP controls remain unchanged.
- `DefaultProcessingFunctionInvoker` received JavaDoc for snapshot lifetime, validation order and direct-call bypass; invocation behavior and public interfaces are unchanged.
- No dependency or POM change was made during corrective implementation. No FreeMarker or CDI integration was introduced.

### Finding disposition

| Finding | Disposition | Evidence |
|---|---|---|
| F1 — Shared observation fixtures | Corrected; recommend close | Independent entry/accepted/attempt/effect/argument observations, rejection calibration, caller images, diagnostics and same-route controls across vector cases. |
| F2 — Individual vector conformance | Corrected; recommend close | 55-row closure matrix records each review disposition, gap, variant/control, actual outcome and residual. |
| F3 — XML isolation and child lifecycle | Corrected; recommend close | Three XML child modes passed exact-target controls, zero-intervening-open checks, phase observations and process cleanup. |
| F4 — Concurrent invocation | Corrected; recommend close | Both restored A–D rounds passed with per-ID results, overlap, bounded waits and cleanup; repeated independently three times. |
| F5 — Registration diagnostics | Corrected; recommend close | PF-006-03 checks Topic context/cause and unchanged state; a failing-first reproduction confirmed the old generic message failed the Topic assertion. |

### Verification environment and commands

- `mvn -version`: Apache Maven `3.9.12`; Ubuntu OpenJDK `21.0.13.1`; runtime `/usr/lib/jvm/java-21-openjdk-amd64`; UTF-8.
- `mvn -B clean test`: **93 passed, 0 failures, 0 errors, 0 skipped**. This is 14 Increment 001 groups / 34 vectors / 38 executable cases plus 19 Increment 002 groups / 55 vectors / 55 executable cases. The combined result is 33 groups, 89 vectors and 93 JUnit cases; internal input variants and controls are not counted as JUnit methods.
- `mvn -B dependency:tree`: accepted Jakarta JSON API `2.1.3`, Parsson `1.1.9`, JUnit Jupiter `5.14.5`; existing FreeMarker `2.3.35` remains test-scoped.
- `mvn -B dependency:tree -Dscope=runtime`: only Jakarta JSON API `2.1.3` and Parsson `1.1.9` are runtime dependencies. The isolated Java caller reports `org.eclipse.parsson.JsonProviderImpl`.
- `mvn -B -Dtest=Pf019ConcurrentInvocationTest test`: three separate post-clean executions, each **2/2 passed**. Each execution contains three four-party barrier rounds (one PF-019-01 round and two PF-019-02 rounds), so nine repeated rounds passed in addition to the three rounds in the clean suite.
- Focused PF-006 evidence: with the original generic mismatch diagnostic temporarily restored, `Pf006FunctionRegistrationTest` produced the expected single assertion failure because the known Topic was absent (3 run, 1 failure, 0 errors/skips). After restoring the correction, the focused group passed 3/3; the final clean suite also passed.
- Clean combined Surefire reports were copied to session scratch before focused repetitions. Final clean evidence is stored outside the repository at `/tmp/junie-session-261216-101238-17d7/candidate002-final-clean-surefire-jdk21`.

Internal variants and controls are additional invocations within those 55 PF JUnit cases, not additional JUnit cases:

| Internal matrix | Executed variants / controls |
|---|---|
| PF-010 | Two missing mandatory positions + two restorations; three invalid keys + three corrected calls; two Java-null values + two JSON-null calls; two optional/zero-parameter empty/null/empty sequences; mandatory empty failure + supplied-position control. |
| PF-011 | Seven JSON roots; eight malformed inputs + eight valid controls; six trailing-content failures + 24 exact whitespace controls (space/tab/CR/LF per prefix). |
| PF-012 | Two accepted documents; seven malformed/namespace inputs + seven bound-prefix controls; five DTD/entity trials plus plain root; two inert hints; lexical echo, unbound-prefix PRE and restored-binding control. |
| PF-013 | Three wrong-format trials (position 0, position 1, swapped strings) + three original-pair controls. |
| PF-015 | Ten valid return texts (eight JSON, two XML); four null/empty POST cases + four valid controls; eight malformed/wrong-format POST cases + eight valid controls; eight isolated XML return trials. |
| PF-016 | Both syntax formats tested on both input and return paths; four runtime exception variants; all four hierarchy/cause types; five diagnostic phases and marker checks. |
| PF-019 | Twelve four-worker barrier rounds total: three in the clean suite and nine across three independent group repetitions; 48 submitted worker outcomes collected by ID. |

Across the isolated XML input and return matrices there were ten external-target validation trials. Each had one exact-target refused open immediately before and after (20 positive-control opens total), zero intervening opens, and one separate permissive-parser calibration per XML child (three calibration opens). These event counts are assertions inside the isolated probes, not inferred from the number of JUnit methods.

### XML security and process-cleanup evidence

PF-012-03 exercised five DTD/entity inputs plus plain-root acceptance; PF-012-04 exercised both inert hint documents; PF-015-04 exercised five DTD/entity returns, both hints and plain-root acceptance. Across the two input vectors and one return vector, all 20 exact-target positive-control opens were refused locally (one immediately before and one after each of ten external-target trials); each validation interval recorded zero opens. Each of the three isolated JVMs also recorded the permissive-parser calibration target. The test function observations established PRE for DTD inputs and POST for malformed DTD returns, including exact attempted return text. No external network or stream was opened.

The three XML child JVMs, independent Java caller and `jdeps` command completed within their 30-second bounds; the final wait and process exit were verified within each five-second cleanup budget. No forced-kill path was needed. Concurrency cleanup passed for all clean and repeated rounds. XML conclusions are limited to the tested JDK/provider and documents; this is not a general claim about all JAXP providers or production resource limits.

### Concurrency and architectural independence

PF-019-01 observed exactly A–D active at the four-party barrier, with per-ID pre/post parameter copies, distinct immutable snapshots, correct shared function identity, exact quoted echo results, one entry/attempt per ID and unchanged caller maps. PF-019-02 observed A/C resolving to v1 and B/D to v2; A, B and C returned the required versioned values, only D failed return validation after its recorded malformed `{` attempt, and no retry occurred. A fresh barrier and corrected D produced four successful per-ID outcomes. These results establish neither parser concurrency nor concurrent registration safety.

PF-018-01's child classpath contained main classes, only the caller's own compiled probe classes, Jakarta JSON API and Parsson. It reported exact direct and mediated `0→7` input/result pairs, two entries, provider discovery, and absent FreeMarker/CDI classes. `jdeps` inspected the compiled processing package without FreeMarker or CDI references. PF-018-02 compared direct malformed input/result bypass against PRE/POST invoker validation using the same function and valid same-route controls.

### Source fingerprints and reports

- Candidate 002 processing Java source fingerprint (40 repo-relative Java files, sorted path/hash lines): `10d7d2b87785232282c8f4cfa60ac6e3bf09cfd7c898bd47ddd59c2c7416b812`.
- `pom.xml`: `981528d18629ed0531eb0c9a8a3c098ef14fdce1967c23970bf3d36597cbfcba`; accepted design: `cbb7510873fcf2fc4c83856beb0b02e23601b61961cf6f06a8b3e6a88c70859d`; accepted Test Plan: `3ab6d310513abcfcb281d5ea7f929462afef3c55cd85b04904acff75c8430d0b`.
- Corrective verification matrix: `documentation/test-reports/002-processing-function-foundation-correction-matrix.md` (55 stable vectors; matrix fingerprint `97dd3302b03b845263e09277c2e8d3e72831601b6b48bcd72a28adb5620644b6`).
- The original Candidate 001 execution record and historical results are preserved verbatim below. The original independent review remains unchanged at `documentation/test-reports/002-processing-function-foundation-review.md`.

### Limitations and pending decisions

- This is Junie's corrective verification, not Codex independent acceptance or Solution Architect acceptance. Candidate 002 is submitted for review; development should pause pending those decisions.
- Parser behavior is verified on the accepted JDK 21 provider and local targets. XSD/schema validation, parser resource bounds, production deployment policy, unsafe function state and concurrent registration are outside this increment.
- Existing Increment 001 source/tests, pre-existing working-tree changes and the accepted dependency configuration were preserved. No staging, commit, push, merge, tag or branch transition occurred.

## Candidate 001 — Historical submission and execution record (preserved)

## Execution record

- Execution date: 2026-12-16 (local time, UTC+11).
- Repository: `harmonia-freemarker-poc`.
- Branch: `feature/002-processing-function-foundation`.
- HEAD/baseline: `0546d1dc9fdeabf7f149388e901c3c4c1ae301ae`.
- Runtime: Ubuntu Linux, amd64; OpenJDK `21.0.13.1` (Ubuntu), runtime `/usr/lib/jvm/java-21-openjdk-amd64`.
- Build tool: Apache Maven `3.9.12`, Maven home `/usr/share/maven`, UTF-8 platform encoding.
- Repository state before this increment's edits already contained modifications to `README.md` and `documentation/design/processing-concept.md`, and untracked accepted design/Test Plan documents. These were preserved. No files were staged; no commit, push, merge, branch operation or tag was performed.

## Resolved dependencies and provider

`mvn -B dependency:tree` resolved:

| Artifact | Resolved version | Scope |
| --- | --- | --- |
| `jakarta.json:jakarta.json-api` | `2.1.3` | compile |
| `org.eclipse.parsson:parsson` | `1.1.9` | runtime |
| `org.freemarker:freemarker` | `2.3.35` | test |
| `org.junit.jupiter:junit-jupiter` | `5.14.5` | test |

`mvn -B dependency:tree -Dscope=runtime` contained only JSON-P API `2.1.3` and Parsson `1.1.9`. The restricted child JVM discovered provider `org.eclipse.parsson.JsonProviderImpl`, asserted by PF-018-01.

## Commands executed

Commands were run with `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64` and that JDK's `bin` first on `PATH`:

```text
mvn -version
mvn -B clean test
mvn -B dependency:tree
mvn -B dependency:tree -Dscope=runtime
mvn -B -Dtest=Pf019ConcurrentInvocationTest test   # three separate executions
```

The clean combined-suite Surefire reports were copied to session scratch before standalone PF-019 executions; the final combined-suite reports were preserved there as well. They are execution evidence only and are not project deliverables.

## Test population and outcome reconciliation

| Population | Groups | Vectors | Executable JUnit cases | Result |
| --- | ---: | ---: | ---: | --- |
| Increment 001 regression | 14 | 34 | 38 | 38 passed, 0 failed, 0 errors, 0 skipped |
| Increment 002 verification | 19 | 55 | 55 | 55 passed, 0 failed, 0 errors, 0 skipped |
| Combined clean suite | 33 | 89 | 93 (`38 + 55`) | 93 passed, 0 failed, 0 errors, 0 skipped |

Increment 002 uses one JUnit test method per accepted vector and no `@ParameterizedTest` methods, so `N = 55`; looped input variations are asserted inside their vector method and do not inflate JUnit's executable-case count. Surefire reported 93 cases for the clean combined suite. The 14 existing `TF` groups contributed 38 cases; all 19 new `PF` classes contributed 55.

## Vector-to-test traceability

Every listed vector is `PASS` in the final clean suite. Individual assertions and their display names carry the full vector ID.

| Group | Passing vector IDs | Executable test class / framework implementation exercised |
| --- | --- | --- |
| PF-001 Topic semantics | PF-001-01, PF-001-02 | `Pf001TopicSemanticsTest`; `Topic` exact equality/hash, preserved characters, null/blank rejection |
| PF-002 Parameter definition | PF-002-01, PF-002-02 | `Pf002ParameterDefinitionTest`; `FunctionParameter`, `Topic`, `SerialisationFormat` validity and format/mandatory metadata |
| PF-003 Return definition | PF-003-01, PF-003-02 | `Pf003ReturnDefinitionTest`; `FunctionReturn` and `SerialisationFormat` validity |
| PF-004 Function definition | PF-004-01, PF-004-02, PF-004-03, PF-004-04 | `Pf004FunctionDefinitionTest`; `ProcessingFunctionDefinition` defensive copy, unique names, complete fields, sparse positions |
| PF-005 Function identity | PF-005-01 | `Pf005FunctionIdentityTest`; `ProcessingFunction.getFunctionName()` default identity |
| PF-006 Function registration | PF-006-01, PF-006-02, PF-006-03 | `Pf006FunctionRegistrationTest`; `InMemoryProcessingFunctionRegistry` atomic publication and validation |
| PF-007 Function resolution | PF-007-01, PF-007-02 | `Pf007FunctionResolutionTest`; registry exact-topic resolution, no fallback |
| PF-008 Function discovery | PF-008-01, PF-008-02, PF-008-03 | `Pf008FunctionDiscoveryTest`; registry retained definitions and immutable name snapshots |
| PF-009 Parameter ordering | PF-009-01, PF-009-02, PF-009-03 | `Pf009ParameterOrderingTest`; `DefaultProcessingFunctionInvoker` natural-order immutable snapshot |
| PF-010 Parameter validation | PF-010-01, PF-010-02, PF-010-03, PF-010-04, PF-010-05 | `Pf010ParameterValidationTest`; invoker parameter contract validation and `FunctionValidationException` |
| PF-011 JSON representation | PF-011-01, PF-011-02, PF-011-03 | `Pf011JsonRepresentationTest`; invoker and `RepresentationValidator` using JSON-P/Parsson |
| PF-012 XML representation | PF-012-01, PF-012-02, PF-012-03, PF-012-04, PF-012-05 | `Pf012XmlRepresentationTest`; invoker and JDK-backed `RepresentationValidator`, plus child interception probe |
| PF-013 Mixed representations | PF-013-01, PF-013-02 | `Pf013MixedRepresentationTest`; invoker dispatches each declared `SerialisationFormat` |
| PF-014 Successful invocation | PF-014-01, PF-014-02 | `Pf014SuccessfulInvocationTest`; registry selection, invoker, representation validator |
| PF-015 Return validation | PF-015-01, PF-015-02, PF-015-03, PF-015-04 | `Pf015ReturnValidationTest`; invoker output phase and `RepresentationValidator` |
| PF-016 Failure propagation | PF-016-01, PF-016-02, PF-016-03, PF-016-04, PF-016-05, PF-016-06 | `Pf016FailurePropagationTest`; invoker and resolution/validation/execution exception hierarchy |
| PF-017 Processing side effects | PF-017-01, PF-017-02 | `Pf017ProcessingSideEffectsTest`; invoker's one-shot execute boundary |
| PF-018 Direct Java invocation | PF-018-01, PF-018-02 | `Pf018DirectJavaInvocationTest`; public contracts, registry/invoker, compiled processing package |
| PF-019 Concurrent invocation | PF-019-01, PF-019-02 | `Pf019ConcurrentInvocationTest`; shared registry/invoker and invocation-local snapshot/validation state |

### Individual vector outcomes

| Vector | Executable test | Outcome |
| --- | --- | --- |
| PF-001-01 | `Pf001TopicSemanticsTest.pf001_01_preserveExactIdentity` | PASS |
| PF-001-02 | `Pf001TopicSemanticsTest.pf001_02_rejectMissingIdentity` | PASS |
| PF-002-01 | `Pf002ParameterDefinitionTest.pf002_01_retainMetadata` | PASS |
| PF-002-02 | `Pf002ParameterDefinitionTest.pf002_02_rejectIncompleteParameter` | PASS |
| PF-003-01 | `Pf003ReturnDefinitionTest.pf003_01_describeReturn` | PASS |
| PF-003-02 | `Pf003ReturnDefinitionTest.pf003_02_requireMetadata` | PASS |
| PF-004-01 | `Pf004FunctionDefinitionTest.pf004_01_isolateDefinition` | PASS |
| PF-004-02 | `Pf004FunctionDefinitionTest.pf004_02_uniqueNames` | PASS |
| PF-004-03 | `Pf004FunctionDefinitionTest.pf004_03_checkCompleteness` | PASS |
| PF-004-04 | `Pf004FunctionDefinitionTest.pf004_04_checkPositionDomain` | PASS |
| PF-005-01 | `Pf005FunctionIdentityTest.pf005_01_deriveIdentity` | PASS |
| PF-006-01 | `Pf006FunctionRegistrationTest.pf006_01_publishCapability` | PASS |
| PF-006-02 | `Pf006FunctionRegistrationTest.pf006_02_rejectDuplicate` | PASS |
| PF-006-03 | `Pf006FunctionRegistrationTest.pf006_03_rejectInvalidRegistration` | PASS |
| PF-007-01 | `Pf007FunctionResolutionTest.pf007_01_selectExactVersion` | PASS |
| PF-007-02 | `Pf007FunctionResolutionTest.pf007_02_refuseFallback` | PASS |
| PF-008-01 | `Pf008FunctionDiscoveryTest.pf008_01_retrieveDefinition` | PASS |
| PF-008-02 | `Pf008FunctionDiscoveryTest.pf008_02_freezeNames` | PASS |
| PF-008-03 | `Pf008FunctionDiscoveryTest.pf008_03_retainRegistrationMetadata` | PASS |
| PF-009-01 | `Pf009ParameterOrderingTest.pf009_01_sortNumerically` | PASS |
| PF-009-02 | `Pf009ParameterOrderingTest.pf009_02_protectSnapshot` | PASS |
| PF-009-03 | `Pf009ParameterOrderingTest.pf009_03_traceSnapshot` | PASS |
| PF-010-01 | `Pf010ParameterValidationTest.pf010_01_optionalGap` | PASS |
| PF-010-02 | `Pf010ParameterValidationTest.pf010_02_mandatoryValues` | PASS |
| PF-010-03 | `Pf010ParameterValidationTest.pf010_03_unknownPositions` | PASS |
| PF-010-04 | `Pf010ParameterValidationTest.pf010_04_nullValues` | PASS |
| PF-010-05 | `Pf010ParameterValidationTest.pf010_05_emptyAndAbsent` | PASS |
| PF-011-01 | `Pf011JsonRepresentationTest.pf011_01_rootCategories` | PASS |
| PF-011-02 | `Pf011JsonRepresentationTest.pf011_02_malformedJson` | PASS |
| PF-011-03 | `Pf011JsonRepresentationTest.pf011_03_exhaustJson` | PASS |
| PF-012-01 | `Pf012XmlRepresentationTest.pf012_01_acceptXml` | PASS |
| PF-012-02 | `Pf012XmlRepresentationTest.pf012_02_completeDocument` | PASS |
| PF-012-03 | `Pf012XmlRepresentationTest.pf012_03_blockDtd` | PASS |
| PF-012-04 | `Pf012XmlRepresentationTest.pf012_04_inertHints` | PASS |
| PF-012-05 | `Pf012XmlRepresentationTest.pf012_05_preserveXml` | PASS |
| PF-013-01 | `Pf013MixedRepresentationTest.pf013_01_preserveMixed` | PASS |
| PF-013-02 | `Pf013MixedRepresentationTest.pf013_02_enforceFormats` | PASS |
| PF-014-01 | `Pf014SuccessfulInvocationTest.pf014_01_traceSuccess` | PASS |
| PF-014-02 | `Pf014SuccessfulInvocationTest.pf014_02_businessDecline` | PASS |
| PF-015-01 | `Pf015ReturnValidationTest.pf015_01_preserveResult` | PASS |
| PF-015-02 | `Pf015ReturnValidationTest.pf015_02_absentResult` | PASS |
| PF-015-03 | `Pf015ReturnValidationTest.pf015_03_completeResult` | PASS |
| PF-015-04 | `Pf015ReturnValidationTest.pf015_04_secureXmlOutput` | PASS |
| PF-016-01 | `Pf016FailurePropagationTest.pf016_01_preExecutionPhases` | PASS |
| PF-016-02 | `Pf016FailurePropagationTest.pf016_02_wrapRuntimeFailure` | PASS |
| PF-016-03 | `Pf016FailurePropagationTest.pf016_03_preserveExecutionException` | PASS |
| PF-016-04 | `Pf016FailurePropagationTest.pf016_04_propagateError` | PASS |
| PF-016-05 | `Pf016FailurePropagationTest.pf016_05_returnPhase` | PASS |
| PF-016-06 | `Pf016FailurePropagationTest.pf016_06_protectDiagnostics` | PASS |
| PF-017-01 | `Pf017ProcessingSideEffectsTest.pf017_01_successEffect` | PASS |
| PF-017-02 | `Pf017ProcessingSideEffectsTest.pf017_02_noRollbackOrRetry` | PASS |
| PF-018-01 | `Pf018DirectJavaInvocationTest.pf018_01_independentClasspath` | PASS |
| PF-018-02 | `Pf018DirectJavaInvocationTest.pf018_02_inspectDependencies` | PASS |
| PF-019-01 | `Pf019ConcurrentInvocationTest.pf019_01_overlapCalls` | PASS |
| PF-019-02 | `Pf019ConcurrentInvocationTest.pf019_02_boundedCleanup` | PASS |

### Individual vector dispositions

The identifiers above are the individual vector dispositions: every identifier in each row passed its stated test method in the final clean suite. In particular, PF-010's invalid-position loop exercised an undeclared positive key, a negative key and a null key; its null-value vector exercised required and optional null values plus the valid JSON text `null`. PF-011 exercised 7 root-value examples, 8 malformed inputs and 6 trailing-content examples plus 4 JSON-whitespace controls. PF-012 exercised 7 malformed/namespace inputs, 5 DTD/entity declarations and inert-hint controls. PF-019 ran four workers through a `CyclicBarrier` inside `execute()`, with two valid outputs and two isolated return-validation failures.

## Test-first and test-effectiveness evidence

- The first Java 21 run of PF-001–PF-004 against unchecked metadata constructors compiled and produced 6 expected failures across topic validity, parameter/return validity, defensive definition ownership, unique parameter names, and complete definition validation. Those failures were resolved in the constructors; the same 10 cases passed afterward.
- A later null-key/value case initially used `Map.of`, which failed before reaching the production constructor. The test was corrected to use null-capable maps; the production constructor then rejected the invalid definitions as specified.
- Negative invocation checks assert that the function entry count remains zero, while positive controls assert subsequent valid calls enter and return. Recording starts at the beginning of `execute()`, independently of argument assertions.
- XML network controls were calibrated without external services. Explicit handler access before and after the parser yielded one intercepted connection and stream each; the permissive-parser calibration yielded two access events. Framework input and output DTD checks each rejected the document with zero intercepted connections and zero streams.
- No defect was injected into production source. Test effectiveness was demonstrated with executable positive controls and genuine failing-first constructor tests rather than manufacturing failures.

## XML security verification

`RepresentationValidator` creates a fresh JDK `DocumentBuilderFactory` for validation. Before creating a parser it establishes namespace awareness, non-validating mode, disabled XInclude, secure processing, empty external DTD/schema access, disabled external general/parameter entities and external DTD loading, and DOCTYPE rejection. It installs a throwing `EntityResolver` and throwing SAX error handler and parses a `StringReader`-backed `InputSource` without a system identifier. Failure to establish the required controls has no permissive fallback.

`XmlInterceptionProbe` runs in a forked JVM and installs a test-only `URLStreamHandlerFactory` for HTTP. Its positive controls prove that explicit URL access and a permissive parser reach the interception point; secure input and output controls prove rejection before any external connection or stream is opened. No real network endpoint was used. This demonstrates the tested JDK/provider behavior; it is not a claim about every possible JAXP provider.

## Architectural independence

- PF-018-01 child JVM classpath was built from code-source locations for `target/classes`, test probe classes, Jakarta JSON API, and Parsson. FreeMarker and CDI classes were both absent by `Class.forName`; the discovered JSON-P provider was `org.eclipse.parsson.JsonProviderImpl`; direct `execute()` plus registry/invoker use completed with exactly two entries.
- PF-018-02 ran `jdeps --multi-release 21` on the compiled processing package with JSON-P dependencies supplied. It exited successfully and found no FreeMarker or `jakarta.enterprise` dependency references.
- Maven runtime dependency evidence contains only Jakarta JSON API and Parsson. The existing FreeMarker dependency remains test-scoped, and no new dependency beyond the accepted JSON-P API/provider was added.

## Concurrency verification

PF-019 uses four fixed worker threads, a start gate, and a four-party barrier reached from `ProcessingFunction.execute()`. Two functions share one registry and one invoker; each receives two calls. The good function returns valid JSON; the second function returns invalid JSON, and those two post-execution validation failures do not affect the good calls. Entry counts remain exactly two per function; tests assert distinct immutable snapshot instances and the correct `{"1", "2"}` / `{"3", "4"}` values for the respective functions. The worker pool is shut down and awaited with bounded timeouts. There is no execution lock or retry mechanism.

PF-019 was run inside the clean combined suite and in three additional independent Maven executions. Each separate execution reported 2/2 vector tests passing; the overlap vector itself completed three barrier rounds each time. No instability, timeout, retry or cross-invocation failure was observed.

## Unexpected findings, deviations and limitations

- The JDK test probe emits a deprecation warning for the test-only global URL handler hook; isolation in child JVMs is required because the hook is process-global. This is not a production dependency or runtime warning from the framework.
- The XML parser's security conclusion is limited to the Java 21 JDK parser exercised here. XML schema/XSD validation, parser resource limits and production network policy are outside this increment's scope.
- Direct Java calls to `ProcessingFunction.execute()` deliberately bypass framework validation; the interface documents that callers own this responsibility. Concurrent safety of an individual function implementation remains its responsibility.
- No discrepancies requiring a contract change were observed. No retries, rollback, schema validation, FreeMarker integration, CDI, Harmonia/HCIM integration, execution context or subsequent increment work was introduced.
- This is implementation evidence for independent review, not Solution Architect acceptance. Codex review and Mark's acceptance remain pending.

## Working-tree and Git controls

The implementation added the Increment 002 classes/tests and this report and updated `pom.xml` for the two accepted JSON-P dependencies. `README.md`, accepted design/Test Plan material, Increment 001 source/tests, and historical test reports were not modified by this implementation. The requested branch and baseline remain unchanged; `git diff --check` passed, the Git index was empty, and no staging or Git closure operation was performed.