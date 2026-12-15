# Test Report — Increment 001 FreeMarker Fundamentals

## Solution Architect decision — 15 December 2026

**Mark Hunter, Solution Architect, formally accepted Increment 001 — FreeMarker Fundamentals** and closed F1 (TF-010-02) and F2 (TF-012-01). The decision covers this experiment only. FreeMarker’s suitability as a production Harmonia dependency remains unresolved.

The decision follows independent implementation review and successful corrective verification. All 38 cases across 14 groups and 34 vectors passed with zero failures, errors or skips. Repeated concurrent runs showed no instability.

## Historical record

**Status: submitted for independent Codex review. Not accepted.** Architectural acceptance belongs solely to Mark Hunter, Solution Architect. This report records execution evidence for the accepted [Test Plan](../test-plans/001-freemarker-fundamentals.md). It does not assess FreeMarker's suitability for Harmonia.

## 1. Execution environment

| Item | Observed value |
| --- | --- |
| Execution date | 15 December 2026, 12:44 +11:00 (final run) |
| Repository / branch | `harmonia-freemarker-poc` / `feature/001-fremarker-fundamentials` |
| Operating system | Linux 7.0.0-48-generic, amd64, locale `en_AU`, platform encoding UTF-8 |
| JDK used by Maven | OpenJDK 21.0.13.1 (Ubuntu), `/usr/lib/jvm/java-21-openjdk-amd64` |
| Environment default JDK | OpenJDK 25.0.5.1, **not** used. `JAVA_HOME` was set to JDK 21 for every Maven run |
| Maven | Apache Maven 3.9.12 |
| Compilation | `maven.compiler.release=21`, using maven-compiler-plugin 3.13.0 (Maven default, not pinned) |

### Resolved dependencies (`mvn dependency:tree -Dscope=test`)

| Artifact | Version | Scope |
| --- | --- | --- |
| `org.freemarker:freemarker` | 2.3.35 | test |
| `org.junit.jupiter:junit-jupiter` (api, params, engine) | 5.14.5 | test |
| `org.junit.platform:junit-platform-commons` / `-engine` | 1.14.5 | test (transitive) |
| `org.opentest4j:opentest4j` | 1.3.0 | test (transitive) |
| `org.apiguardian:apiguardian-api` | 1.1.2 | test (transitive) |
| `org.apache.maven.plugins:maven-surefire-plugin` | 3.5.6 | build plugin |

At runtime, `Configuration.getVersion()` reported `2.3.35` (TF-001-01).

## 2. Commands

```
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
mvn -version
mvn -B clean test
mvn -B -q dependency:tree -Dscope=test
for i in $(seq 1 20); do mvn -B test -Dtest=Tf014ConcurrentExecutionTest; done
```

## 3. Summary of results (final `mvn -B clean test`)

| Executed | Passed | Failed | Errors | Skipped | Build |
| --- | --- | --- | --- | --- | --- |
| 38 | 38 | 0 | 0 | 0 | SUCCESS |

The 38 executions are 34 vectors, where TF-004-01 and TF-006-02 each run 3 parameter cases (34 − 2 + 6 = 38). All 14 groups and all 34 vector IDs appear in `target/surefire-reports`. None has a `failure`, `error` or `skipped` element.

## 4. Traceability and per-vector outcomes

All test classes are in `src/test/java/net/fhirfactory/harmonia/freemarker/fundamentals/`. Every JUnit display name begins with the vector ID.

| Vector | Implementing test (class#method) | Outcome |
| --- | --- | --- |
| TF-001-01 | `Tf001InterpreterInitialisationTest#tf001_01_verifyConfiguration` | Pass |
| TF-001-02 | `Tf001InterpreterInitialisationTest#tf001_02_reuseConfiguration` | Pass |
| TF-002-01 | `Tf002DynamicInterpretationTest#tf002_01_interpretRuntimeText` | Pass |
| TF-002-02 | `Tf002DynamicInterpretationTest#tf002_02_replaceSource` | Pass |
| TF-003-01 | `Tf003VariablesAndAssignmentsTest#tf003_01_shadowAnInput` | Pass |
| TF-003-02 | `Tf003VariablesAndAssignmentsTest#tf003_02_isolateALocal` | Pass |
| TF-004-01 | `Tf004ConditionalProcessingTest#tf004_01_selectBranches` (parameterised) | Pass, 3 of 3 cases |
| TF-004-02 | `Tf004ConditionalProcessingTest#tf004_02_rejectAStringCondition` | Pass |
| TF-005-01 | `Tf005IterativeProcessingTest#tf005_01_preserveSequenceOrder` | Pass |
| TF-005-02 | `Tf005IterativeProcessingTest#tf005_02_handleEmptySequence` | Pass |
| TF-005-03 | `Tf005IterativeProcessingTest#tf005_03_visitMapEntries` | Pass |
| TF-006-01 | `Tf006StructuredInformationTest#tf006_01_deriveNestedData` | Pass |
| TF-006-02 | `Tf006StructuredInformationTest#tf006_02_distinguishAbsentAndPresentPaths` (parameterised) | Pass, 3 of 3 cases |
| TF-007-01 | `Tf007NativeFtlFunctionsTest#tf007_01_composeResults` | Pass |
| TF-007-02 | `Tf007NativeFtlFunctionsTest#tf007_02_omitRequiredArgument` | Pass |
| TF-008-01 | `Tf008JavaBackedFunctionsTest#tf008_01_preservePositions` | Pass |
| TF-008-02 | `Tf008JavaBackedFunctionsTest#tf008_02_rejectWrongArity` | Pass |
| TF-008-03 | `Tf008JavaBackedFunctionsTest#tf008_03_rejectWrongType` | Pass |
| TF-009-01 | `Tf009JavaBackedDirectivesTest#tf009_01_bindByName` | Pass |
| TF-009-02 | `Tf009JavaBackedDirectivesTest#tf009_02_rejectOmission` | Pass |
| TF-009-03 | `Tf009JavaBackedDirectivesTest#tf009_03_rejectExtraName` | Pass |
| TF-010-01 | `Tf010ReturnValueHandlingTest#tf010_01_calculateWithScalar` | Pass |
| TF-010-02 | `Tf010ReturnValueHandlingTest#tf010_02_consumeStructuredAndAbsentResults` | Pass |
| TF-011-01 | `Tf011OutputIndependentProcessingTest#tf011_01_processWithoutText` | Pass |
| TF-011-02 | `Tf011OutputIndependentProcessingTest#tf011_02_discardRenderedTextAndRetainEffects` | Pass |
| TF-011-03 | `Tf011OutputIndependentProcessingTest#tf011_03_functionOnlyOutputIndependentProcessing` | Pass |
| TF-012-01 | `Tf012ExceptionPropagationTest#tf012_01_locateSyntaxFailure` | Pass |
| TF-012-02 | `Tf012ExceptionPropagationTest#tf012_02_locateInterpretationFailure` | Pass |
| TF-012-03 | `Tf012ExceptionPropagationTest#tf012_03_traceJavaMethodFailure` | Pass |
| TF-012-04 | `Tf012ExceptionPropagationTest#tf012_04_traceJavaDirectiveFailure` | Pass |
| TF-013-01 | `Tf013ExecutionIsolationTest#tf013_01_inspectPerCallState` | Pass |
| TF-013-02 | `Tf013ExecutionIsolationTest#tf013_02_separateFtlScopeFromJavaState` | Pass |
| TF-014-01 | `Tf014ConcurrentExecutionTest#tf014_01_shareConfiguration` | Pass |
| TF-014-02 | `Tf014ConcurrentExecutionTest#tf014_02_shareParsedTemplate` | Pass |

### Parameter case outcomes

| Vector | Case (Surefire index) | Input | Expected / observed output | Outcome |
| --- | --- | --- | --- | --- |
| TF-004-01 | [1] | `n=-1` | `low` | Pass |
| TF-004-01 | [2] | `n=0` | `zero` | Pass |
| TF-004-01 | [3] | `n=1` | `high` | Pass |
| TF-006-02 | [1] absent parent | empty root | `unknown` | Pass |
| TF-006-02 | [2] null leaf | `user={name:null}` (`HashMap`) | `unknown` | Pass |
| TF-006-02 | [3] present leaf | `user={name:Ada}` | `Ada` | Pass |

### Multi-run vectors (separate runs within one test method)

| Vector | Run | Asserted and observed |
| --- | --- | --- |
| TF-002-02 | A, B, A | `5`, `8`, `5`. Distinct instances with the same name |
| TF-011-01 | `Writer.nullWriter()` | 2 entries, `[(P,2),(P,3)]` |
| TF-011-01 | `StringWriter` control | 2 entries, `[(P,2),(P,3)]`, output `""` |
| TF-011-02 | `StringWriter` control | Text `startend`, method `(9,4)` ×1, directive `(D,5)` ×1 |
| TF-011-02 | `Writer.nullWriter()` | Method `(9,4)` ×1, directive `(D,5)` ×1. No text buffer exists on this path |
| TF-011-03 | `Writer.nullWriter()` | Completed normally. 4 `apply` entries, accepted pairs `[(P,2),(C,2),(P,3),(C,3)]` |
| TF-011-03 | `StringWriter` | Completed normally. 4 `apply` entries, accepted pairs `[(P,2),(C,2),(P,3),(C,3)]`, output exactly `""` (0 characters) |
| TF-013-01 | Environment A, then B | `newA` / `newB`. `getVariable("seen")` is `A` / `B`. Environments are distinct. Neither root gains `seen` |
| TF-013-02 | First (fails), then second | First: `InvalidReferenceException`, writer empty. Second: `ok`. Shared recorder `[(A,1),(B,1)]` |

**TF-011-03 specifically.** In both runs the data model contained only `xs` and `apply`. `apply` is a `TemplateMethodModelEx` and not a `TemplateDirectiveModel`, and the FTL source contains no `<@` directive call. All four actions were therefore performed by the Java function alone. The `confirmation` assignments, whose values FTL never reads, still invoked `apply` (`(C,2)` and `(C,3)` recorded). This shows that `<#assign>` evaluates its right-hand side eagerly.

## 5. Independent concurrency execution (TF-014)

TF-014 was run 20 more times as separate Maven/JVM invocations (`-Dtest=Tf014ConcurrentExecutionTest`), in addition to the full-suite runs.

| Runs | TF-014-01 | TF-014-02 | Timeouts / broken barriers / cleanup failures |
| --- | --- | --- | --- |
| 20 independent + 2 full-suite | 22 / 22 pass | 22 / 22 pass | 0 |

No instability was observed. Each run took a few tens of milliseconds, far inside the shared 30-second deadline. The barrier forces all four `process` calls to be in progress at the same moment. Each passing run therefore shows four genuinely overlapping executions on one `Configuration` (TF-014-01) and on one parsed `Template` (TF-014-02). It does not show race freedom for all schedules.

## 6. Experimental findings (observed evidence)

Diagnostics were captured with a throwaway probe outside the repository. It used the same baseline configuration on JDK 21 and is not part of the deliverable.

| Area | Observation |
| --- | --- |
| Configuration | `DefaultObjectWrapper` is the effective default wrapper at `VERSION_2_3_35`. All step-2 settings read back as configured. Classic compatibility is off. |
| Parse failure (TF-012-01) | `freemarker.core.ParseException` thrown by the `Template` constructor. `getTemplateName()` = `TF-012-01.ftl`, line 1, column 39 (end of input). Message: "Unexpected end of file reached. You have an unclosed #if." The `record` directive was never entered. |
| Non-boolean condition (TF-004-02) | `NonBooleanException`, line 1, column 6, blamed expression `flag`. "Expected a boolean, but this has evaluated to a string". |
| Missing FTL argument (TF-007-02) | Thrown type is `freemarker.core._MiscTemplateException`, an internal class extending `TemplateException`. Message: `When calling function "scale", required parameter "y" (parameter #2) was not specified.` |
| Missing variable (TF-012-02) | `InvalidReferenceException`, blamed expression `missing`, source name `TF-012-02.ftl`, line 1, column 3. |
| Java callback failure (TF-008-02/03, TF-009-02/03, TF-012-03/04) | A `TemplateModelException` thrown by a callback reaches the caller of `Template.process` **unwrapped**, as the top-level exception. Its Java cause is the direct `getCause()`, preserved by identity. FreeMarker adds template location: TF-012-03 at line 1, column 1, and TF-012-04 at line 1, column 24, which is the `<@failDirective/>` call. |
| Partial effects (TF-012-04, TF-013-02) | Effects completed before a failure remain in Java state, and later calls in the same template never run. FreeMarker performs no rollback. |
| Isolation (TF-003, TF-013) | `<#assign>` and `<#local>` never write into the supplied Java root map. Each `process` call starts with fresh FTL variables, but supplied Java objects keep state between calls, including after a failed call. |
| Absent values (TF-006-02, TF-010-02) | A Java `null`, whether as a map value or as a `TemplateMethodModelEx` return value, behaves as *missing* and is handled by `!`. |
| Positional vs named binding (TF-008, TF-009) | Functions bind strictly by position. Directives receive a name→model map. FreeMarker checks neither arity nor names for Java callbacks: unknown names and missing parameters reach Java unchanged, and validation is the callback's responsibility. A string literal `"9"` arrives as `TemplateScalarModel`, not as a number. |
| Supplementary (not a vector) | An unchecked `IllegalStateException` thrown directly by a `TemplateMethodModelEx` is wrapped (with `wrapUncheckedExceptions=true`) in `_MiscTemplateException`, with the original as cause and blamed expression `m()`. |

## 7. Deviations from predicted behaviour

**None.** Every prediction in the accepted Test Plan held on first execution. No assertion, vector, expected outcome or the Test Plan itself was changed.

Because every vector passed on its first run, the red phase of test-first development was not observed naturally. To show that the central assertions can fail, a temporary mutation was applied to `ApplyMethod`: it stopped recording `C` calls. TF-011-03 then failed with `expected <[(P,2), (C,2), (P,3), (C,3)]> but was <[(P,2), (P,3)]>`. The mutation was reverted before the final run.

## 8. Unexpected behaviours

These are observations for architectural assessment. They are not deviations:

1. **Internal exception types.** Missing FTL function arguments and wrapped unchecked callback exceptions surface as `freemarker.core._MiscTemplateException`. The underscore prefix marks it as non-public API. Callers can rely only on the public supertype `TemplateException`, plus message text or the cause chain, to classify these failures.
2. **No wrapper layer for checked callback failures.** The Test Plan allowed for `TemplateModelException` "at top or in chain". In practice it was always at the top. A host therefore cannot tell, from the exception type alone, whether a `TemplateModelException` came from FreeMarker or from a Java callback.
3. **Parse location.** The parse error for an unclosed `#if` is reported at end of input (column 39), not at the opening `#if` (column 24).

## 9. Outstanding technical issues

- `README.md`, which has pre-existing unstaged changes, still says that the Test Plan is "awaiting Solution Architect review" and that the project "has no interpreter or test dependencies". It was deliberately left unchanged to preserve the working tree. An update needs authorisation.
- The POM `groupId` is `net.fhirfactory.hamornia` (spelling as found). It was left unchanged as unrelated configuration. The test package uses `net.fhirfactory.harmonia.freemarker.fundamentals`.
- `maven-compiler-plugin` is not pinned and resolves to 3.13.0 through Maven 3.9.12 defaults. Pinning it was not in the authorised dependency table.

## 10. Known limitations

- `Writer.nullWriter()` shows that no text was *retained*. It cannot show that FreeMarker *produced* no text: formatting work and writes may still happen and then be discarded (TF-011-02).
- TF-014 samples overlapping execution under one controlled schedule per run. It is not proof of thread safety, and it uses only test-local callbacks, never shared ones.
- Only trusted, finite, single-line FTL was exercised. Resource limits, sandboxing, untrusted input, template loading or caching, and production execution controls are outside Increment 001.
- Observations apply to FreeMarker 2.3.35 with `incompatible_improvements=2.3.35` and the step-2 settings. A different handler, for example a non-rethrowing one, would change the failure semantics.

## 11. Observed evidence vs architectural conclusions

**Observed (this report):** FTL supplied at runtime made decisions and drove iteration, invoked Java functions and directives, and consumed their structured return values. All 34 vectors passed, including the function-only TF-011-03, with the rendered output discarded or empty.

**Not concluded:** whether FreeMarker is suitable for Harmonia's Ergon or Digital Twin Behaviour. That depends on later increments and on assessment of the unexpected behaviours above, and the decision rests with the Solution Architect.

## 12. Corrective execution — 15 December 2026

Sections 1–11 retain Junie's original submission. Following the independent review, the Solution Architect authorised Codex to correct TF-010-02, TF-012-01 and the three housekeeping items. Codex implemented and verified those changes on `feature/001-fremarker-fundamentials`. The accepted plan remains unchanged. The [corrective verification](001-freemarker-fundamentals-review.md#corrective-verification--15-december-2026) records the revised recommendation. Implementation acceptance remains pending.

With `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64`, `mvn -version` reported Ubuntu OpenJDK 21.0.13.1, Maven 3.9.12, Linux amd64, UTF-8 and locale `en`. The clean build finished at 14:02:12 +11:00. Maven identified `net.fhirfactory.harmonia:harmonia-freemarker-poc`, compiled 21 test sources with the explicitly pinned Compiler Plugin 3.13.0 and javac release 21, and ran Surefire 3.5.6. FreeMarker 2.3.35 and JUnit Jupiter 5.14.5 remain test-scoped. README now documents the tested setup and current status. These updates resolve section 9.

| Command | Runs | Passed | Failures | Errors | Skips |
| --- | ---: | ---: | ---: | ---: | ---: |
| `mvn -B clean test` | 1 | 38/38 | 0 | 0 | 0 |
| `mvn -B test -Dtest=Tf014ConcurrentExecutionTest` | 3 | 6/6 | 0 | 0 | 0 |

The clean Surefire XML matched every class and method in section 4 against the accepted plan. All 14 groups and 34 IDs ran. TF-004-01 and TF-006-02 each ran indices 1–3, with one execution for each remaining ID. Both concurrency vectors passed in each separate repeat, with no timeout, broken barrier or cleanup failure.

- **TF-010-02** recorded two attempts and exactly the accepted keys `[A,Z]`. The original active flag, sequence arithmetic and missing-value fallback still yielded `8/none`.
- **TF-012-01** raised ParseException during construction for `TF-012-01.ftl` at line 1 with zero recorder entries. Only a separate valid control was processed. The same recorder then contained one entry, `(A,1)`, and the writer was empty.
- **TF-011-03** again completed through the Java function alone. The null writer path recorded four calls `[(P,2),(C,2),(P,3),(C,3)]`. The StringWriter path recorded four calls `[(P,2),(C,2),(P,3),(C,3)]` and zero characters.
