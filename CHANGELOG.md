# Changelog

## Unreleased

### Added
- Java 17 CLI support for preview and explicit apply synchronization modes.
- JUnit 5 unit and integration coverage for preview/apply, missing and invalid sources, stale plans, path safety, reporting, and partial failures.
- Local SHA-256 preview fingerprints and deterministic Markdown report generation.
- Copilot instructions and review agent/prompt configuration for the documentation-sync workflow.
- Verification report and test evidence documents.

### Changed
- Synchronize only content inside `<!-- docs-sync:begin -->` / `<!-- docs-sync:end -->` managed markers.
- Require a no-write preview and fingerprint-checked explicit apply before target updates.
- Preserve human-authored target content outside managed markers.
- Use ordered, UTF-8 source discovery and write-if-changed target/report behavior.

### Fixed
- Reject symlink/path escapes and stale configuration, source, target, or manifest state.
- Continue independent document processing after per-file failures and return non-zero process status for operational or validation failures.
- Escape terminal control characters in preview output.
- Centralize SHA-256 digest formatting.

### Security
- Use secure directory-relative atomic target replacement where the Java provider supports it.
- Fail closed when secure directory streams or secure atomic relative moves are unavailable.
- Keep preview manifests free of Markdown bodies and reject manifests outside the configured configuration directory.

### Known Limitations
- The Windows provider used in verification lacks `SecureDirectoryStream`, so changed-target apply fails closed.
- Symbolic-link creation and the supported secure-directory-stream success path were not executable on this Windows host.
- Direct concurrent target changes after fingerprint validation remain unsupported.
- GitHub Actions, dependency vulnerability scanning, semantic cross-document validation, Jira, Confluence, automatic commits, and publishing remain outside or unverified for the MVP.
