# Copilot Instructions

- Preserve the deterministic, local-only MVP boundary in `requirements.md`.
- Never overwrite content outside `<!-- docs-sync:begin -->` / `<!-- docs-sync:end -->`.
- Do not add external services, automatic publishing, or commits without an approved requirement.
- Add focused JUnit 5 tests for behavior changes, especially missing files and malformed markers.
- Run `mvn test` with Java 17 before proposing a change.
