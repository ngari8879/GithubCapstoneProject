# Test Evidence

## Verification Environment

- Date: 2026-12-21
- OS: Windows 11
- Java: OpenJDK 17.0.21.1, Temurin
- Maven: 3.10.3
- JUnit: 5.11.4
- Maven wrapper: absent

## Commands Executed

```text
java -version
mvn -version
mvn clean verify
mvn dependency:tree
git --no-pager status --short
git --no-pager diff --check
```

## Maven Results

```text
Tests run: 31, Failures: 0, Errors: 0, Skipped: 2
BUILD SUCCESS
Total time: 8.549 s
```

Evidence locations:

- `target/surefire-reports/TEST-com.example.docssync.HashingTest.xml`
- `target/surefire-reports/TEST-com.example.docssync.SyncApplicationTest.xml`
- `target/surefire-reports/TEST-com.example.docssync.SyncConfigTest.xml`
- `target/surefire-reports/TEST-com.example.docssync.SyncServiceTest.xml`

## Unit Test Summary

- Hashing: 1 executed, 1 passed
- Application: 4 executed, 4 passed
- Configuration: 3 executed, 3 passed
- Synchronization service: 23 executed, 21 passed, 2 skipped
- Total: 31 executed, 29 passed, 0 failed, 0 errors, 2 skipped

## Integration Evidence

The JUnit integration-style tests in `SyncApplicationTest` and `SyncServiceTest` used `@TempDir` fixtures and covered preview/apply, stale state, missing and invalid sources, partial failure, target preservation, path safety, deterministic report behavior, and fail-closed secure writes.

No real-project synchronization was executed.

## Idempotency Evidence

Passed test:

- `repeatedPreviewDoesNotRewriteAnIdenticalReport`

It verifies that repeated preview with identical report content does not rewrite the report.

## Documentation Validation

Compared source content against target managed sections for:

- `source/requirements.md` and `synced-docs/requirements.md`
- `source/user-story.md` and `synced-docs/user-story.md`
- `source/architecture.md` and `synced-docs/architecture.md`
- `source/implementation-plan.md` and `synced-docs/implementation-plan.md`

All four matched. Each target had valid `docs-sync` begin/end markers and the source had a top-level title.

## Security Evidence

Passed or exercised controls:

- Source traversal rejection
- Config/report/target root containment
- Terminal control-character escaping
- Stale manifest/source/target/config rejection
- Partial read/write failures
- Unsupported secure-provider fail-closed apply

Not exercised:

- Symlink creation because Windows denied creation privileges
- Secure-directory-stream success because the default provider did not support it
- Hosted permission or untrusted-PR behavior because no workflow exists

## GitHub Actions Evidence

No `.github/workflows/` directory is present. Hosted CI results are unavailable and GitHub Actions behavior is NOT VERIFIED.

## Dependency Evidence

`mvn dependency:tree` completed with `BUILD SUCCESS`. The dependency tree contains test-scoped JUnit Jupiter 5.11.4 and JUnit Platform/OpenTest4J dependencies. No runtime dependency is declared.

Dependency vulnerability status is NOT VERIFIED because no approved vulnerability scanner/advisory result was available.

## Known Failures

- No Maven or JUnit failures occurred.
- Two platform-dependent tests were skipped.
- `synced-docs/sync-report.md` contains an existing generated timestamp; current code and tests expect volatile timestamps to be omitted.
