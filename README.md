# Harmonia FreeMarker PoC

Can a Java application use externally supplied FreeMarker Template Language (FTL) to make decisions, invoke Java capabilities and consume their results without retaining a rendered document?

This independent proof of concept investigates that question for Harmonia's Ergon and Digital Twin Behaviour implementations. The [processing concept](documentation/design/processing-concept.md) describes two candidate ways to express processing logic. No Harmonia runtime is required. FreeMarker remains a candidate and evidence against adoption is a useful result.

## Increment 001 — FreeMarker Fundamentals

**Mark Hunter, Solution Architect, accepted Increment 001 on 15 December 2026** and closed both review findings. FreeMarker’s suitability as a production Harmonia dependency remains unresolved.

The implementation follows the [accepted Test Plan](documentation/test-plans/001-freemarker-fundamentals.md). Its 34 vectors across 14 groups exercise direct API calls, observable Java effects, failure handling and concurrent reuse. Two parameterised vectors bring the suite to 38 cases. All 38 passed with zero failures, errors or skips. See the [Test Report](documentation/test-reports/001-freemarker-fundamentals.md) and [review report](documentation/test-reports/001-freemarker-fundamentals-review.md).

From the repository root, check that `mvn -version` reports Java 21, then run `mvn -B clean test`. All examples live under `src/test/java`. Apache FreeMarker 2.3.35 and JUnit Jupiter 5.14.5 are test-scoped. The build pins Maven Compiler Plugin 3.13.0 (release 21) and Surefire 3.5.6. See [engineering instructions](AGENTS.md).

## Increment 002 — ProcessingFunction Foundation

**Mark Hunter, Solution Architect, accepted Candidate 003 on 16 December 2026 and closed F1–F5.** Acceptance covers Increment 002 only. Production suitability for Harmonia integration remains open.

The foundation supports direct Java execution and validated invocation through an exact Topic registry, independently of FreeMarker, CDI, Harmonia and HCIM. Candidate 003 preserves the public contracts and conforms to D1–D6 in the [design](documentation/design/processing-function-foundation.md). All 55 vectors across 19 groups met the [Test Plan](documentation/test-plans/002-processing-function-foundation.md). The combined suite passed all 93 cases, including 38 Increment 001 regressions, with zero failures, errors or skips.

See the [Test Report and retained snapshot details](documentation/test-reports/002-processing-function-foundation.md), [corrective verification matrix](documentation/test-reports/002-processing-function-foundation-correction-matrix.md) and [final verification report](documentation/test-reports/002-processing-function-foundation-candidate-003-review.md). Increment 003 awaits architectural discussion and separate implementation authorisation.

## Proposed roadmap

| Increment | Scope |
| --- | --- |
| 001 | FreeMarker Fundamentals |
| 002 | ProcessingFunction Foundation |
| 003 | Sequential Processing |
| 004 | Interpreted Processing |
| 005 | CDI Integration |
| 006 | Execution Constraints and Suitability Assessment |

Each increment informs the next decision. Later work depends on the evidence and separate authorisation.
