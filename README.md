# Harmonia FreeMarker PoC

Can a Java application use externally supplied FreeMarker Template Language (FTL) to make decisions, invoke Java capabilities and consume their results without retaining a rendered document?

This independent proof of concept investigates that question for Harmonia's Ergon and Digital Twin Behaviour implementations. The [processing concept](documentation/design/processing-concept.md) describes two candidate ways to express processing logic. No Harmonia runtime is required. FreeMarker remains a candidate and evidence against adoption is a useful result.

## Increment 001 — FreeMarker Fundamentals

**Mark Hunter, Solution Architect, accepted Increment 001 on 15 December 2026** and closed both review findings. FreeMarker’s suitability as a production Harmonia dependency remains unresolved.

The implementation follows the [accepted Test Plan](documentation/test-plans/001-freemarker-fundamentals.md). Its 34 vectors across 14 groups exercise direct API calls, observable Java effects, failure handling and concurrent reuse. Two parameterised vectors bring the suite to 38 cases. All 38 passed with zero failures, errors or skips. See the [Test Report](documentation/test-reports/001-freemarker-fundamentals.md) and [review report](documentation/test-reports/001-freemarker-fundamentals-review.md).

From the repository root, check that `mvn -version` reports Java 21, then run `mvn -B clean test`. All examples live under `src/test/java`. Apache FreeMarker 2.3.35 and JUnit Jupiter 5.14.5 are test-scoped. The build pins Maven Compiler Plugin 3.13.0 (release 21) and Surefire 3.5.6. See [engineering instructions](AGENTS.md).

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
