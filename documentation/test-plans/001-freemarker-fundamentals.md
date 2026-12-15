# Increment 001 — FreeMarker Fundamentals

**Test Plan accepted by Mark Hunter, Solution Architect.** The 33 existing vectors and the specified addition of TF-011-03 bring the total to 34 test vectors across 14 groups. Implementation requires separate Solution Architect authorisation. No vectors have been implemented or executed.

Can trusted FTL supplied at runtime control processing, invoke Java and use returned information even when the caller discards all text? TF-011 provides the direct evidence. The other groups isolate the language, Java integration, failure and reuse behaviours needed to interpret that evidence.

## Investigation and proposed baseline

Checked 15 December 2026. These are recommendations for the later implementation assignment. The existing POM specifies Java source and target 21 and declares no dependencies.

| Component | Evidence and recommendation |
| --- | --- |
| Apache FreeMarker | Pin `org.freemarker:freemarker:2.3.35`, the [latest stable release](https://freemarker.apache.org/freemarkerdownload.html) dated 27 August 2026. See [release notes](https://freemarker.apache.org/docs/versions_2_3_35.html), [Central metadata](https://repo.maven.apache.org/maven2/org/freemarker/freemarker/maven-metadata.xml) and [published POM](https://repo.maven.apache.org/maven2/org/freemarker/freemarker/2.3.35/freemarker-2.3.35.pom). Java SE 8 or later is required, which includes 21. Confirm actual operation with the suite on JDK 21. |
| Integrations | No mandatory third-party runtime dependencies. Optional facilities include [logging bridges](https://freemarker.apache.org/docs/pgui_misc_logging.html), [servlet integration](https://freemarker.apache.org/docs/pgui_misc_servlet.html) and [XML processing](https://freemarker.apache.org/docs/xgui.html) with XPath providers such as Jaxen or Xalan. None is needed here. |
| JUnit and Maven | Use `org.junit.jupiter:junit-jupiter:5.14.5`, the latest [published 5.x aggregate](https://repo.maven.apache.org/maven2/org/junit/jupiter/junit-jupiter/maven-metadata.xml), for Jupiter assertions, parameterised tests and engine. Use test scope for both libraries while all examples live in tests. Pin `org.apache.maven.plugins:maven-surefire-plugin:3.5.6` as a [released 3.5.x runner](https://repo.maven.apache.org/maven2/org/apache/maven/plugins/maven-surefire-plugin/maven-metadata.xml) with [JUnit Platform support](https://maven.apache.org/surefire/maven-surefire-plugin/examples/junit-platform.html). Confirm discovery by vector ID. |

### Published contracts and limits

The [2.3.35 JavaDoc archive](https://repo.maven.apache.org/maven2/org/freemarker/freemarker/2.3.35/freemarker-2.3.35-javadoc.jar) fixes the API reference for this experiment. The linked Apache manual and online JavaDocs may advance.

| Area | Documented behaviour | Evidence to obtain |
| --- | --- | --- |
| Configuration | [Configuration](https://freemarker.apache.org/docs/api/freemarker/template/Configuration.html) supports typed setters and [string settings](https://freemarker.apache.org/docs/pgui_config_settings.html). Pin the compatibility constant explicitly. It controls selected behaviour changes independently of the installed jar. | TF-001 checks actual settings and reuse. |
| Parsing and execution | [Template](https://freemarker.apache.org/docs/api/freemarker/template/Template.html) parses a source String at construction. Direct construction bypasses loader caching. A compiled template here means a reusable parsed representation. Each `process` creates a fresh [Environment](https://freemarker.apache.org/docs/api/freemarker/core/Environment.html) holding variables, settings and model references. `createProcessingEnvironment` permits explicit inspection around `Environment.process()`. | TF-002 and TF-013 check source replacement, variable lifetime and object identity. Java objects can still carry state across calls. |
| Information model | The [default wrapper](https://freemarker.apache.org/docs/pgui_datamodel_objectWrapper.html) exposes Java values through `TemplateModel` interfaces. String-keyed maps behave as hashes, lists as sequences and scalars retain types. Java null normally behaves as missing. See [expressions](https://freemarker.apache.org/docs/dgui_template_exp.html), [scope](https://freemarker.apache.org/docs/dgui_misc_var.html) and [directives](https://freemarker.apache.org/docs/ref_directive_alphaidx.html). | TF-003–007 and TF-010 check shadowing, control flow, missing values and structured results. Wrapping supplies no general deep copy. |
| Java extensions | [TemplateMethodModelEx](https://freemarker.apache.org/docs/api/freemarker/template/TemplateMethodModelEx.html) receives positional models in `exec(List)`. FreeMarker wraps ordinary Java results. [TemplateDirectiveModel](https://freemarker.apache.org/docs/api/freemarker/template/TemplateDirectiveModel.html) receives the environment, named models, loop variables and optional nested body. Its `execute` returns void. | TF-008–010 check binding and return types. Validation rules below belong to the example callbacks. |
| Output | `process` accepts a Writer. Java 21's [Writer.nullWriter()](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/io/Writer.html#nullWriter()) discards writes while open. Formatting and evaluation can still cost time and memory. | TF-011 checks effects independently of text. Discarded text alone cannot establish that no writes occurred. |
| Failures | [ParseException](https://freemarker.apache.org/docs/api/freemarker/core/ParseException.html) extends `IOException`. [Error handling](https://freemarker.apache.org/docs/pgui_config_errorhandling.html) distinguishes processing errors (`TemplateException`) from I/O failures. [TemplateModelException](https://freemarker.apache.org/docs/api/freemarker/template/TemplateModelException.html) can carry a Java cause. | TF-012 checks phase, diagnostic location, cause preservation and partial effects under the selected handler. No general rollback or uniform wrapping of arbitrary unchecked exceptions is assumed. |
| Sharing | [Multithreading guidance](https://freemarker.apache.org/docs/pgui_misc_multithreading.html) permits safely published configurations and templates treated as immutable after setup. Shared models and extensions must themselves be safe for concurrent access. | TF-014 samples concurrent reuse under controlled conditions. It cannot prove race freedom for all schedules. |

Use only trusted, finite test inputs. The [Apache FAQ](https://freemarker.apache.org/docs/app_faq.html) discusses risks of user-supplied templates. Exposed Java capabilities, resource consumption and partial effects require separate assessment. FreeMarker is no secure sandbox. Test deadlines do not enforce production execution limits.

## Common procedure and acceptance rules

These defaults apply to every row unless the row overrides them. Each row supplies a stable ID, objective, setup and input, representative FTL, procedure, predicted outcome and mandatory checks. **Accept a vector only when every listed assertion holds for every supplied case**, including the shared rules. A negative case requires the specified failure at the specified phase. Unexpected failures, missed calls, skips and timeouts cannot pass.

1. After implementation authorisation, verify `mvn -version` reports Java 21. Use JUnit Jupiter under `src/test/java`. Include the ID in the displayed test name. Document class and method intent with JavaDoc and explain non-obvious FTL locally. Keep native calls visible, without an interpreter facade.
2. Construct `Configuration(Configuration.VERSION_2_3_35)` with default object wrapping, UTF-8 default encoding, `Locale.ROOT`, `TemplateExceptionHandler.RETHROW_HANDLER`, `logTemplateExceptions=false` and `wrapUncheckedExceptions=true`. Leave classic compatibility off. Finish settings before sharing. The encoding governs byte sources, while a Java String already contains characters.
3. Start with a fresh string-keyed Java map, empty unless specified. Braces and brackets below denote Java maps and lists, bare words used as data values are strings, numbers are integers and booleans are Java booleans. Bind callbacks by the names shown. Use no files, external services or shared mutable fixtures.
4. “Run” means construct `new Template(id + ".ftl", source, cfg)` from the exact single-line String, then call `template.process(model, writer)` once. Use a fresh `StringWriter` unless overridden. For repeated calls reuse the parsed template with fresh models and writers unless stated. Compare complete output exactly, including whitespace. Success requires normal return. Assert construction separately from processing for failures.
5. Use JUnit assertions on values, call records and exception objects. Compare numeric values independently of concrete Number subclasses. Check stable diagnostics instead of full messages. Never infer success from logs. Each callback record starts empty and belongs to one invocation unless explicitly shared.

## Vectors

### TF-001 — Interpreter initialisation

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-001-01 Verify configuration | Fresh baseline, empty map | `ready` | Inspect settings, then run | Selected runtime and configuration are effective | Runtime version and incompatible improvements both equal 2.3.35, wrapper is a DefaultObjectWrapper, all settings in step 2 match, output `ready` |
| TF-001-02 Reuse configuration | One configured instance, `n=3` | `${n?c}` then `${(n+1)?c}` | Construct two named templates and process both | Both inherit the same configuration | Both `getConfiguration()` references are the original instance, outputs `3` and `4` respectively |

### TF-002 — Dynamic interpretation

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-002-01 Interpret runtime text | Java String, `name=Zoë` | `Hi ${name} ✓` | Run directly from memory | Interpolation preserves Unicode | Output `Hi Zoë ✓`, template name matches ID plus suffix |
| TF-002-02 Replace source | Same logical name, `x=4` | `${(x+1)?c}` then `${(x*2)?c}` | Construct A then B, run A, B, A | Each keeps its parsed expression | Distinct instances, same name, exact outputs `5`, `8`, `5` |

### TF-003 — Variables and assignments

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-003-01 Shadow an input | Mutable root `n=2` | `<#assign n=n+1><#assign n=n*2>${n?c}` | Run and inspect root | Reassignment affects the namespace | Output `6`, root still exactly `{n:2}` |
| TF-003-02 Isolate a local | Empty root | `<#assign x="outer"><#function f><#local x="inner"><#return x></#function>${f()}/${x}` | Run | Local binding ends at return | Output `inner/outer`, root remains empty |

### TF-004 — Conditional processing

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-004-01 Select branches | `n` in −1, 0, 1 | `<#if n lt 0>low<#elseif n == 0>zero<#else>high</#if>` | Run once per value | Exactly one branch per call | Outputs `low`, `zero`, `high` respectively |
| TF-004-02 Reject a string condition | `flag` is the string `"true"` | `<#if flag>yes<#else>no</#if>` | Parse then process | No implicit boolean coercion | Parse succeeds, processing throws `NonBooleanException`, writer empty |

### TF-005 — Iterative processing

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-005-01 Preserve sequence order | `xs=[3,1,3]` | `<#list xs as x>${x?c}<#sep>,</#list>` | Run | Duplicates retained | Output `3,1,3` |
| TF-005-02 Handle empty sequence | `xs=[]` | `<#list xs as x>item<#else>empty</#list>` | Run | Only fallback executes | Output `empty` |
| TF-005-03 Visit map entries | `m={b:2,a:1}` | `<#list m as k,v>${k}=${v?c};</#list>` | Run, split complete records and sort in Java | Both associations survive any iteration order | Exactly two records, sorted values `a=1` and `b=2`, no extra text |

### TF-006 — Structured information

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-006-01 Derive nested data | `order={lines:[{qty:2},{qty:5}]}` | `<#assign result={"total":order.lines[0].qty+order.lines[1].qty}>${result.total?c}` | Run and compare input to original values | FTL builds a derived hash | Output `7`, entire input unchanged |
| TF-006-02 Distinguish absent and present paths | Empty root, then `user={name:null}` in a null-capable map, then `user={name:Ada}` | `${(user.name)!"unknown"}` | Run all three | Whole-path default handles absent parent and null leaf | Outputs `unknown`, `unknown`, `Ada` respectively |

### TF-007 — Native FTL functions

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-007-01 Compose results | `n=3`, no callbacks | `<#function scale x y><#return x*y></#function>${scale(scale(n,2),4)?c}` | Run | Numeric return feeds another call | Output `24` |
| TF-007-02 Omit required argument | Empty root | `<#function scale x y><#return x*y></#function>${scale(3)}` | Parse then process | Argument binding fails | Parse succeeds, `TemplateException` during processing identifies missing `y`, writer empty |

### Java fixtures for TF-008–014

Use small test-local examples. Names below are root model keys. Record entry counts before validation and accepted arguments only after validation. Use `TemplateNumberModel.getAsNumber()` and `TemplateScalarModel.getAsString()` for the relevant inputs. Validate arity before indexing. Reject invalid input with `TemplateModelException` carrying the indicated short marker. Markers are controlled by the example, independent of FreeMarker's diagnostic wording.

- `subtract` implements `TemplateMethodModelEx`. Require exactly two numbers (markers `arity` and `number`), record the ordered pair and return the first minus the second as a Java number.
- `record` implements `TemplateDirectiveModel`. Require exactly `id` (string) and `qty` (number). Reject missing `qty` with `missing-qty` and unexpected names with `unknown-name`. Append the decoded pair to an in-memory list, write nothing and expect no body or loop variables.
- `lookup` implements `TemplateMethodModelEx`. Record the single string key. Return an ordinary Java map `{active:true,values:[4,7]}` for `A` and Java null for `Z`.
- `apply` implements `TemplateMethodModelEx`. Require exactly two positional arguments, a string identifier followed by a number. Record each accepted pair in invocation order, return an ordinary Java map with `success=true` and write no document output.
- `failMethod` and `failDirective` take no arguments. Each records entry and throws `TemplateModelException` with a pre-created, invocation-specific `IllegalStateException` as cause. Retain that cause in the test for identity comparison. These deliberately model translated Java failures.

### TF-008 — Java-backed functions

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-008-01 Preserve positions | `subtract`, `a=9,b=4` | `${subtract(a,b)?c},${subtract(b,a)?c}` | Run and inspect calls | Reversal changes sign | Output `5,-5`, two entries, numeric pairs exactly [(9,4),(4,9)] |
| TF-008-02 Reject wrong arity | `subtract` | `${subtract(9)}` | Run to failure | Java rejects one argument | Processing raises `TemplateModelException` containing `arity`, one entry, no accepted pair or text |
| TF-008-03 Reject wrong type | `subtract` | `${subtract("9",4)}` | Run to failure | String stays a scalar | First argument is a scalar model, processing raises `TemplateModelException` containing `number`, one entry, no accepted pair or text |

### TF-009 — Java-backed directives

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-009-01 Bind by name | `record` | `<@record id="A" qty=2/><@record qty=3 id="B"/>` | Run and inspect both entries | Source order of names is immaterial | Two entries, pairs exactly [(A,2),(B,3)], both bodies null, both loop arrays empty, writer empty |
| TF-009-02 Reject omission | `record` | `<@record id="A"/>` | Run to failure | Missing required name | Processing raises `TemplateModelException` containing `missing-qty`, one entry, no pair or text |
| TF-009-03 Reject extra name | `record` | `<@record id="A" qty=2 extra=1/>` | Run to failure | Unknown parameter reaches Java | Processing raises `TemplateModelException` containing `unknown-name`, one entry, no pair or text |

### TF-010 — Return-value handling

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-010-01 Calculate with scalar | `subtract` | `<#assign delta=subtract(9,4)>${(delta*3)?c}` | Run | Java result supports FTL arithmetic | Sole pair (9,4), one entry, output `15` |
| TF-010-02 Consume structured and absent results | `lookup` | `<#assign r=lookup("A")><#if r.active>${(r.values[1]+1)?c}</#if>/${lookup("Z")!"none"}` | Run and inspect keys | Boolean controls branch, sequence yields number, null selects fallback | Exactly two calls with keys [A,Z] in order, output `8/none` |

### TF-011 — Output-independent processing

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-011-01 Process without text | `record`, `xs=[0,2,3]` | `<#list xs as x><#if x gt 0><@record id="P" qty=x/></#if></#list>` | Run with `Writer.nullWriter()`, then repeat with fresh recorder and StringWriter as control | Only positive values cause effects, template emits no document | For each run exactly two entries and pairs [(P,2),(P,3)], control writer empty |
| TF-011-02 Discard rendered text and retain effects | `subtract` and `record` | `start<#assign d=subtract(9,4)><@record id="D" qty=d/>end` | Run once with StringWriter and once with fresh fixtures and `Writer.nullWriter()` | Discarding output leaves the calculation and Java action intact | Control text `startend`, each run has one method entry (9,4) and one directive entry (D,5), no retained text buffer on discard path |
| TF-011-03 Function-only output-independent processing | `xs=[0,2,3]`, `apply` as the sole Java callback, no custom directives | `<#list xs as x><#if x gt 0><#assign result=apply("P",x)><#if result.success><#assign confirmation=apply("C",x)></#if></#if></#list>` | Parse once. Process first with `Writer.nullWriter()`, then with `StringWriter`, using a fresh model and recorder for each run | For each positive value, the returned map’s `success` flag controls the confirmation call. Assignment invokes `apply` even though FTL never reads `confirmation` | Both runs complete normally. In each run all actions go through `TemplateMethodModelEx` alone, with exactly four entries and accepted pairs in order `[(P,2),(C,2),(P,3),(C,3)]`. Exact `StringWriter` output is `""` |

### TF-012 — Exception propagation

Keep construction and processing in separate assertion scopes. Use the vector filename and one-based line number. Check Java cause identity by walking the cause chain, allowing intervening wrappers.

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-012-01 Locate syntax failure | `record` available, unclosed conditional | `<@record id="A" qty=1/><#if true>broken` | Attempt construction only | Parsing fails before any processing | `freemarker.core.ParseException` at construction, matching template name and line 1, zero entries |
| TF-012-02 Locate interpretation failure | `record`, no `missing` | `${missing}<@record id="A" qty=1/>` | Construct, then process | Missing value stops evaluation | Construction succeeds, `InvalidReferenceException` during processing, blamed expression `missing`, matching name and line 1, no text or entries |
| TF-012-03 Trace Java method failure | `failMethod` and `record` | `${failMethod()}<@record id="A" qty=1/>` | Construct, process, inspect cause | Java error reaches caller and prevents later action | Construction succeeds, processing throws `TemplateException` with `TemplateModelException` at top or in chain and original cause by identity, one method entry, zero directive entries, no text |
| TF-012-04 Trace Java directive failure | `record` and `failDirective` | `<@record id="A" qty=1/><@failDirective/><@record id="B" qty=2/>` | Construct, process, inspect cause and records | Prior effect remains and later call is skipped | Construction succeeds, processing throws `TemplateException` with `TemplateModelException` at top or in chain and original cause by identity, one failing entry, exactly one record entry (A,1), no text |

### TF-013 — Execution isolation

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-013-01 Inspect per-call state | One template, `id=A` then `id=B` | `${seen!"new"}<#assign seen=id>${seen}` | Create two environments via `createProcessingEnvironment(model,writer)`, process A then B and inspect both with `getVariable("seen")` | Each starts clean and keeps its own binding | Different environment identities, outputs `newA` and `newB`, final scalar values A and B respectively, neither root contains `seen` |
| TF-013-02 Separate FTL scope from Java state | One template, deliberately shared `record`, first `id=A` without `endValue`, then `id=B,endValue=ok` | `<#assign n=(n!0)+1><@record id=id qty=n/>${endValue}` | Call `Template.process` twice, catching first failure | Failed call leaves Java effect, next call starts clean | First `InvalidReferenceException` and empty writer, second succeeds with `ok`, shared recorder has exactly two entries [(A,1),(B,1)] |

### TF-014 — Concurrent execution

For each vector use one fully configured instance and a fixed pool of four workers. Submit four tasks before releasing a start gate. For deterministic overlap, bind a test-only `meet` directive in each model that waits on the same four-party barrier inside processing, writes nothing and counts visits per task. Use one round, one call per worker and no serial lock around processing. Return task observations keyed by input ID.

Use a shared 30-second monotonic deadline for gate, barrier and future waits, with only remaining time available to each wait. On timeout, broken barrier or unexpected worker exception fail the vector with the affected ID. In `finally` release the gate, cancel outstanding work, call `shutdownNow()` and require termination within five seconds. Inspect every future on the success path. Both vectors require exactly one visit per task, four distinct IDs, no missing or duplicate results and successful cleanup. No sleeps, throughput thresholds or completion-order assumptions.

| ID and objective | Preconditions and input | FTL | Procedure | Expected outcome | Required assertions |
| --- | --- | --- | --- | --- | --- |
| TF-014-01 Share configuration | IDs A–D, per-task model and writer, shared configuration | `<@meet/>${id}-A` with final literal replaced by each task's own ID | After gate each worker constructs its own uniquely named template then processes it | Independent sources and inputs use one configuration | All configuration references identical, four distinct templates, exact ID-to-output mapping A→A-A, B→B-B, C→C-C, D→D-D |
| TF-014-02 Share parsed template | IDs A–D with `qty` 1–4 respectively, task-local `record`, model and writer | `<#assign mine=id><@meet/><@record id=mine qty=qty/>${mine}:${qty?c}` | Parse once before submission, process same instance in all workers | Namespace and callbacks stay local through overlap | Same template and configuration identities throughout, outputs A→`A:1`, B→`B:2`, C→`C:3`, D→`D:4`, each recorder contains exactly its own single matching pair |

## Execution evidence and decision

After authorisation and implementation, run `mvn clean test` from the repository root on Java 21. Confirm a successful build and reconcile Surefire results to all 34 IDs across all 14 groups, including every parameter case. A green build with missing vectors is insufficient. Retain the JDK, Maven and resolved library versions, command, per-vector outcomes, diagnostics and deviations in a Test Report under `documentation/test-reports/` after execution. Repeat the concurrency group independently and report any instability.

Acceptance requires all 34 vectors to pass, including all three in TF-011. For TF-011-03, report successful completion and the ordered invocation records separately for each writer. Confirm that only the Java function performed the actions and that the `StringWriter` contained zero characters.

Junie should keep these examples independent of the [conceptual types](../design/processing-concept.md). Exclude function registration, serialisation infrastructure, CDI, Harmonia/HCIM, Digital Twin models, workflow or durability mechanisms, production resource controls and Spring. Codex independently reviews the implementation and evidence. Mark Hunter decides acceptance and whether further investigation is warranted. A failed prediction should be investigated and reported even if it argues against FreeMarker adoption.
