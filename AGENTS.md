# Engineering instructions

## Responsibilities and scope

- Mark Hunter is the Solution Architect and decides architecture, scope and acceptance. ChatGPT works as an architectural and engineering peer.
- Codex investigates technical questions, develops Test Plans and independently reviews implementation against accepted specifications and plans. Junie implements authorised work against those accepted documents.
- Keep this independent PoC simple. Work on one authorised increment at a time. Submit evidence and unresolved issues to Mark for acceptance before advancing. Plan acceptance alone does not authorise implementation.
- Verify the repository, current branch and working tree before editing. Preserve existing changes and exact branch names, including `feature/001-fremarker-fundamentials`. Obtain explicit Solution Architect authorisation before any commit, push, merge, branch creation or transition.

## Engineering practice

- Target Java 21. Check `mvn -version` for the active JDK. Use Maven's standard source and resource layout, UTF-8 and JUnit 5. Keep tests independently runnable with `mvn test` from the project root.
- Prefer established Java and Jakarta EE capabilities. Use native FreeMarker APIs directly. Avoid speculative abstractions, unnecessary dependencies, Spring and Spring Boot. Keep CDI and Harmonia integration out of Increment 001.
- Write meaningful class-level and method-level JavaDoc, including in tests. Explain purpose, relevant inputs, effects and failure behaviour. Comment on surprising semantics or design choices.
- Once authorised, start with a failing test for each accepted behaviour, then make the smallest change that satisfies it. Use small fixtures, readable FTL and descriptive names that include the vector ID. Keep examples useful as executable engineering references.
- Assert results, effects and failures explicitly. Avoid console-based checks, shared mutable fixtures and timing assumptions. Bound concurrent work and clean it up.
- During independent review, check coverage against vector IDs, reproduce the Maven run on Java 21, inspect assertions and report deviations and residual risks. Record results under `documentation/test-reports/` only after execution. Preserve unexpected findings for architectural assessment.
