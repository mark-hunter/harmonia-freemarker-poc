# Independent implementation review — Increment 001 FreeMarker Fundamentals

## Solution Architect decision — 15 December 2026

**Mark Hunter, Solution Architect, formally accepted Increment 001 — FreeMarker Fundamentals** and closed F1 (TF-010-02) and F2 (TF-012-01). The decision covers this experiment only. FreeMarker’s suitability as a production Harmonia dependency remains unresolved.

The decision follows independent implementation review and successful corrective verification. All 38 cases across 14 groups and 34 vectors passed with zero failures, errors or skips. Repeated concurrent runs showed no instability.

## Historical record

**Recommendation — REQUEST CHANGES** · 15 December 2026 · For Mark Hunter, Solution Architect

All 38 executions passed, including the function-only experiment. The evidence supports investigating a common ProcessingFunction contract. Two narrow gaps prevent an unqualified statement that every shared rule and precondition is met. I recommend closing F1 and F2 and repeating the clean suite before acceptance. No experimental prediction failed. This review records no acceptance, dependency decision or authorisation for another increment.

## Baseline and scope

Reviewed the working copy of `harmonia-freemarker-poc` on `feature/001-fremarker-fundamentials`, tracking the same name on origin, HEAD `3529ba7f23e8a7b900cc228b72774cbcfd927611`. The submission extends beyond HEAD and the index. I read [AGENTS.md](../../AGENTS.md), the [processing concept](../design/processing-concept.md), the complete [accepted plan](../test-plans/001-freemarker-fundamentals.md), [submitted report](001-freemarker-fundamentals.md), README, working POM and all 21 Java files under [fundamentals](../../src/test/java/net/fhirfactory/harmonia/freemarker/fundamentals/). No production Java sources were present.

| Initial Git state | Paths |
| --- | --- |
| Staged | `.gitignore` and `pom.xml` |
| Unstaged tracked | `README.md` and further changes to `pom.xml` |
| Untracked | `AGENTS.md`, concept, plan, submitted report, report directory placeholder, 14 test classes, 7 supporting classes and test resource placeholder |

Working file SHA-256 values identify the review inputs independently of HEAD.

| Input | SHA-256 |
| --- | --- |
| Plan | `e0724f40ff641fc04625259f46de3e535bcf80594f598decf2676b9c6edca300` |
| Submission report | `35fd8df40dae243672d6ca5c572cf8e7fe7ffe14e471236591165a8b2e183e34` |
| POM | `875e010d2bb75a6cc22b6ca72d2bb8284441d5210a6d2f5e24d418734f603505` |

## Independent execution

From the project root I selected Ubuntu OpenJDK 21.0.13.1 in place of the shell default 25.0.5.1. Maven 3.9.12 reported Linux 7.0.0-48-generic amd64, UTF-8 and locale `en` (Junie reported `en_AU`). The template configuration explicitly uses `Locale.ROOT`.

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
mvn -version
mvn -B clean test
mvn -B dependency:tree -Dscope=test
# Repeated as five separate Maven invocations
mvn -B test -Dtest=Tf014ConcurrentExecutionTest
```

The clean build finished at 12:57:33 +11:00. Compiler Plugin 3.13.0 compiled 21 test sources with javac release 21. Surefire 3.5.6 used JUnitPlatformProvider. The dependency tree resolved test-scoped FreeMarker 2.3.35 and Jupiter 5.14.5 (API, params, engine), Platform commons and engine 1.14.5, OpenTest4J 1.3.0 and API Guardian 1.1.2. TF-001-01 also checked the loaded FreeMarker version.

| Execution | Groups | Cases passed | Failures | Errors | Skips |
| --- | ---: | ---: | ---: | ---: | ---: |
| Clean suite | 14 | 38/38 | 0 | 0 | 0 |
| Five additional TF-014 builds | 1 each | 10/10 | 0 | 0 | 0 |

I copied the clean Surefire XML before the focused runs overwrote TF-014. I matched plan IDs to XML suite filenames and case method names, checked them against the submitted class and method table, and checked the JVM version and failure, error and skip elements in each run. XML uses Java method names and parameter indices. Source annotations provide the hyphenated display IDs. Both parameter sources matched indices 1–3 in order. The total is 32 single cases plus six parameter cases. No extra or missing vector, disabled test, conditional exclusion or skip was found.

## Findings and disposition

**F1 — Medium, shared fixture rule, TF-010-02.** `LookupMethod.java:35–42` validates arity and type before recording a key and has no entry counter. The exact keys and successful return under the rethrow handler are strong evidence for the two valid calls. The plan explicitly requires counting entries before validation independently of accepted arguments. A rejected entry would leave no entry record. Record entry on arrival and assert two entries alongside the existing key and output checks. No additional input case is needed.

**F2 — Medium, ineffective assertion, TF-012-01.** `Tf012ExceptionPropagationTest.java:47–54` allocates a recorder but never makes it available to FreeMarker. The zero count on that object is guaranteed regardless of parser behaviour. The constructor exception, name and line checks are valid. Since construction takes no root model, make that same recorder available as a configuration shared variable on this fresh configuration before construction. Keep the construction-only scope. An independent temporary probe with that binding reproduced the predicted result below. The submitted regression test still lacks the connection.

**F3 — Low, engineering process.** Junie reports first-pass success and one later mutation. That does not establish the failing-first sequence required by AGENTS.md for each behaviour. The untracked sources provide no development history to verify the sequence or historical edits. Retain this qualification and capture initial failing evidence during future authorised work. No retrospective reconstruction is warranted.

The submitted “None” under deviations holds for predicted outcomes. It overlooks F1 and F2 as conformance issues. I found no evidence of substituted FTL, relaxed expected results or deliberate changes to make the suite pass.

## Vector disposition matrix

Each row identifies the method in the corresponding `TfNNN…Test` class. I compared the supplied models, single-line FTL, execution order and assertions to the plan. All rows passed in Surefire. “Gap” identifies a review finding despite that result. For negative cases below, processing failures follow successful construction unless explicitly marked as parse failures.

| Vector | Test method | Review | Inputs, operation and checked result |
| --- | --- | --- | --- |
| TF-001-01 | `tf001_01_verifyConfiguration` | Pass | Empty root, runtime and compatibility 2.3.35, default wrapper, UTF-8, ROOT, rethrow, logging off, unchecked wrapping on, classic off, `ready`. |
| TF-001-02 | `tf001_02_reuseConfiguration` | Pass | Two named templates with n=3, same configuration by identity, n and n+1 render 3 and 4. |
| TF-002-01 | `tf002_01_interpretRuntimeText` | Pass | In-memory interpolation preserves `Hi Zoë ✓` and exact ID filename. |
| TF-002-02 | `tf002_02_replaceSource` | Pass | x=4, distinct same-name add and multiply templates, A/B/A gives 5/8/5. |
| TF-003-01 | `tf003_01_shadowAnInput` | Pass | Increment then double mutable n=2, output 6, root exactly unchanged. |
| TF-003-02 | `tf003_02_isolateALocal` | Pass | Function-local x shadows namespace x, `inner/outer`, root empty. |
| TF-004-01 | `tf004_01_selectBranches` | Pass | CSV −1, 0, 1 select `low`, `zero`, `high` respectively (3/3). |
| TF-004-02 | `tf004_02_rejectAStringCondition` | Pass | String “true” in if raises NonBooleanException, empty writer. |
| TF-005-01 | `tf005_01_preserveSequenceOrder` | Pass | List [3,1,3] with separator renders `3,1,3` exactly. |
| TF-005-02 | `tf005_02_handleEmptySequence` | Pass | Empty list selects only `empty`. |
| TF-005-03 | `tf005_03_visitMapEntries` | Pass | Map b→2, a→1, terminal delimiter required, split retains empty fields, sorted records exactly a=1 and b=2. |
| TF-006-01 | `tf006_01_deriveNestedData` | Pass | Nested quantities 2 and 5 form a hash total of 7, whole mutable input compared to a fresh graph. |
| TF-006-02 | `tf006_02_distinguishAbsentAndPresentPaths` | Pass | Whole-path default for absent parent, real null leaf and Ada gives unknown, unknown, Ada (3/3). |
| TF-007-01 | `tf007_01_composeResults` | Pass | Nested native scale calls on 3 with 2 and 4 produce 24 without callbacks. |
| TF-007-02 | `tf007_02_omitRequiredArgument` | Pass | scale(3) raises TemplateException identifying quoted y, empty writer. |
| TF-008-01 | `tf008_01_preservePositions` | Pass | 9 and 4 reversed, two ordered pairs (9,4),(4,9), output `5,-5`. |
| TF-008-02 | `tf008_02_rejectWrongArity` | Pass | One argument, TemplateModelException with arity, one entry, no accepted pair or text. |
| TF-008-03 | `tf008_03_rejectWrongType` | Pass | String “9” and 4, first scalar and nonnumeric, TemplateModelException with number, one entry, no pair or text. |
| TF-009-01 | `tf009_01_bindByName` | Pass | Reordered names, two entries (A,2),(B,3), both null bodies, zero loop slots each, empty writer. |
| TF-009-02 | `tf009_02_rejectOmission` | Pass | Only id supplied, TemplateModelException with missing-qty, one entry, no pair or text. |
| TF-009-03 | `tf009_03_rejectExtraName` | Pass | Extra name supplied, TemplateModelException with unknown-name, one entry, no pair or text. |
| TF-010-01 | `tf010_01_calculateWithScalar` | Pass | One subtraction (9,4), assigned result times three renders 15. |
| TF-010-02 | `tf010_02_consumeStructuredAndAbsentResults` | Gap F1 | Active flag, list index 1 plus one and null fallback give `8/none`, keys exactly A,Z. Entry counting absent. |
| TF-011-01 | `tf011_01_processWithoutText` | Pass | [0,2,3] filtered to two records (P,2),(P,3) per writer, empty control. |
| TF-011-02 | `tf011_02_discardRenderedTextAndRetainEffects` | Pass | Control `startend` then discard without buffer, each one subtraction (9,4) and one record (D,5). |
| TF-011-03 | `tf011_03_functionOnlyOutputIndependentProcessing` | Pass | Positive values trigger primary and confirmation functions only, both ordered lists, counts and empty control verified below. |
| TF-012-01 | `tf012_01_locateSyntaxFailure` | Gap F2 | Unclosed if raises ParseException at construction, correct filename and line 1. Zero entries checked on disconnected recorder. |
| TF-012-02 | `tf012_02_locateInterpretationFailure` | Pass | Missing before record raises InvalidReferenceException blaming missing, correct filename and line 1, zero entries and text. |
| TF-012-03 | `tf012_03_traceJavaMethodFailure` | Pass | One failing method, translated exception and original cause identity, zero subsequent records, empty writer. |
| TF-012-04 | `tf012_04_traceJavaDirectiveFailure` | Pass | One failing directive, translated exception and cause identity, exactly one prior (A,1), no later B or text. |
| TF-013-01 | `tf013_01_inspectPerCallState` | Pass | Distinct environments, newA/newB, final scalar seen values A/B inspected after both runs, neither root gains seen. |
| TF-013-02 | `tf013_02_separateFtlScopeFromJavaState` | Pass | Missing endValue first raises InvalidReferenceException with no text, next returns ok, shared Java recorder exactly two entries (A,1),(B,1). |
| TF-014-01 | `tf014_01_shareConfiguration` | Pass | Four unique templates on one configuration, per-ID literal and interpolation yield A-A, B-B, C-C, D-D. |
| TF-014-02 | `tf014_02_shareParsedTemplate` | Pass | One template and configuration, mine crosses barrier, outputs A:1, B:2, C:3, D:4, each recorder holds only its own pair. |

## Function-only processing

TF-011-03 parses once. Each fresh root holds only `xs=[0,2,3]` and a fresh `ApplyMethod`. The test checks the key set, method interface, absence of a directive interface and absence of custom directive calls. The actual FTL uses built-in list, if and assign. Java validates the scalar and number and appends the decoded pair. Its returned map supplies the Boolean for `result.success`. The confirmation assignment has no reader, yet both C actions occurred.

| Path in order | Completion | Entries | Exact accepted pairs | Text |
| --- | --- | ---: | --- | --- |
| Writer.nullWriter() | Normal | 4 | `[(P,2),(C,2),(P,3),(C,3)]` | Discarded |
| StringWriter | Normal | 4 | `[(P,2),(C,2),(P,3),(C,3)]` | `""`, zero characters |

Only the true result was supplied, as specified. Suppression on false remains untested. TF-011-02 shows why discarded text alone proves neither zero rendering work nor zero writes.

The reported mutation is credible. Suppressing only C **recording** leaves four entries at `ApplyMethod.java:38` but only two P pairs. The null-writer equality assertion at `Tf011OutputIndependentProcessingTest.java:129` would fail first with the reported difference. The second path has its own equality check. I did not mutate the submission or independently witness the historical run.

## Failure and isolation evidence

The tests use public exception types and separate construction from execution. TF-012-03/04 walk from the thrown TemplateException through its causes, checking for TemplateModelException and the pre-created IllegalStateException by reference. The rethrow handler stops later work in these examples. Completed Java effects survive. TF-013 directly distinguishes fresh interpreter bindings from state retained by a deliberately reused Java object even after failure.

I also ran a temporary Java probe outside the repository against the compiled fixtures and Surefire classpath. With `record` exposed through the fresh configuration, the unclosed conditional failed at line 1, column 39, with zero entries. The translated method and directive failures surfaced as top-level TemplateModelException at line 1, columns 1 and 24 respectively, each with its original direct cause. Missing y and a separate unchecked method failure produced the internal `_MiscTemplateException`. The latter preserved its cause. These details corroborate the submitted observations. Internal names, exact columns and uniform wrapping are unsuitable as general contracts. A host needs a way to distinguish callback failures from interpreter errors beyond the top-level type.

## Concurrent reuse

Both vectors passed **6/6 each** including the clean run. Five focused suite times were 0.195, 0.185, 0.195, 0.195 and 0.202 seconds. No timeout, broken barrier or cleanup failure occurred. These are independent samples, separate from Junie's reported runs.

Four tasks are submitted to four workers before gate release. Each task binds its own counting meet directive. A shared four-party barrier inside processing and exactly one visit per ID establish overlapping interpretations. TF-014-01 constructs distinct templates after release. TF-014-02 parses before submission and assigns mine before the barrier. Each worker uses its own model and writer, with a local recorder in the second vector. Identity comparisons, exact ID sets, returned IDs, outputs and singleton recorder snapshots avoid reliance on completion order.

Gate, barrier and future waits share the remaining budget from one 30-second nanoTime deadline. All futures are read on success. Failures identify the affected task, though a waiting peer may time out before the original failing future is inspected. Finally releases the gate, requests cancellation, calls shutdownNow and checks termination within five seconds. Exceptional cleanup paths were inspected, not fault-injected. The barrier establishes neither simultaneous parsing nor general race freedom. Shared mutable callbacks, throughput and enforceable termination of arbitrary templates remain untested.

## Engineering quality and housekeeping

The small configuration factory, local fixtures and group-specific concurrency helper keep native calls visible. JavaDoc generally explains intent and surprising FTL semantics. Inline strings match the plan. Numeric normalisation avoids Number subtype assumptions. The project stays within test scope and excludes Spring, CDI, Harmonia/HCIM, Digital Twin models, registration, serialisation infrastructure, workflow, durability and production controls.

- **Low, reference quality.** Some private helpers lack JavaDoc, including SubtractMethod.toNumber and canonical. BaselineConfiguration overstates protection against upgrade drift. The compatibility constant selects specific behaviours. ApplyMethod receives no writer argument, but that alone cannot guarantee a Java callback has no access to output. The actual fixture only records in memory.
- **Low, compiler warning.** An independent javac `-Xlint:unchecked` pass located the warning at SubtractMethod.java:40, copying FreeMarker’s raw argument list. A wildcard-typed local would avoid the unchecked invocation. No observed case was affected.
- **Low, README.** Replace pending plan, implementation and dependency statements with accepted plan, executed submission, review status and actual test dependencies. Preserve existing edits and leave acceptance to Mark.
- **Low, coordinates.** Correct `net.fhirfactory.hamornia` to `net.fhirfactory.harmonia` during authorised finalisation. This changes the Maven artifact coordinates.
- **Low, build reproducibility.** Explicitly pin Maven Compiler Plugin 3.13.0, verified in both lifecycle compiler goals. The working POM pins Surefire and sets release 21 but inherits the compiler plugin version.

## Architectural assessment

Trusted runtime FTL can select and order Java actions, use native structured results and perform observable work without retaining a document. This is sufficient evidence to investigate ProcessingFunction. The fixtures implement FreeMarker interfaces and pass Java models. The proposed interpreter-independent Java contract instead takes integer-keyed serialised strings and returns serialised information. This experiment establishes no mapping between those representations.

Documented capabilities beyond the experiments include loader/cache operation, byte-source decoding, string settings and nested directive bodies. The tests establish no sandbox, rollback, durable effects or production resource bounds. Open questions include Topic naming and version selection, registration, mandatory argument validation, key-defined ordering independent of map iteration, JSON/XML conversion, failure classification and responsibility for partial effects.

Direct Java invocation through a common contract, sequential and interpreted ActionBody execution, CDI, integration and operational suitability remain deferred. FreeMarker remains a candidate. Mark Hunter retains the decision on Increment 001 and any subsequent investigation.

## Corrective verification — 15 December 2026

**Revised recommendation — ACCEPT Increment 001.** The original REQUEST CHANGES recommendation and findings above describe the pre-correction submission. After conducting that independent review, Codex implemented the authorised corrections and verified its own work. This section is a corrective verification by the implementer. Mark Hunter retains acceptance authority. The recommendation covers only the fundamentals experiment and confers no approval for production adoption or further work.

### F1 — TF-010-02, recommend closure

The original fixture recorded only accepted keys. Source inspection now shows `LookupMethod.exec` incrementing its own counter before checking arity or type. It appends a key only after successful scalar decoding. The added test assertion initially could not compile against the old fixture because it had no entry counter. The corrected test passed with two entries, exactly `[A,Z]` in order and unchanged output `8/none`.

A temporary Java probe outside the suite exercised the compiled fixture directly. An empty argument list and a numeric argument raised the expected arity and string validation errors. Attempts rose to two with zero accepted keys. Supplying A then Z increased attempts to four with only `[A,Z]` accepted. This distinguishes the counters even when validation fails, without adding a plan vector.

### F2 — TF-012-01, recommend closure

The original recorder was unreachable. Before binding, the new identity check failed because the configuration returned null. The corrected test places the local recorder under `record` in the root model. Since construction takes no model, the test also exposes that same object on its private configuration and verifies identity before parsing.

Only construction of the invalid source occurs inside the exception assertion. ParseException identified `TF-012-01.ftl`, line 1. The recorder had zero entries at that point. A separately parsed valid prefix then ran with the model and produced exactly one `(A,1)` entry and no text. The invalid template was never executed.

### Regression and remaining observations

The [corrective run](001-freemarker-fundamentals.md#12-corrective-execution--15-december-2026) on JDK 21 passed all 38 cases across 14 groups and 34 vectors with no failures, errors or skips. Three further Maven invocations each passed both TF-014 vectors. The repeat suite times were 0.205, 0.191 and 0.187 seconds. The original limits on concurrency claims still apply.

The README, groupId and compiler pin now match the reviewed dispositions. F3 remains a historical limitation on evidence of the original development sequence. The low-severity JavaDoc observations and existing unchecked warning in SubtractMethod remain outside the authorised corrections. None changes the observed outcomes or blocks the revised recommendation.
