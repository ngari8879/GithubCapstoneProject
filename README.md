# Automated Documentation Sync

A Java 17 command-line MVP that synchronizes local Markdown source files into a documentation folder. It updates only content between managed markers, leaving surrounding human-authored documentation intact. Missing required source files and basic Markdown quality issues are listed as `Not Found` or validation findings in the generated report.

## Run

Requirements: Java 17 and Maven.

```powershell
mvn test
mvn exec:java "-Dexec.args=--preview"
```

By default, the application reads `docs-sync.properties` from the project root. To use another configuration:

```powershell
mvn exec:java "-Dexec.args=--config path\to\docs-sync.properties"
```

The configuration paths are relative to the configuration file. `sourceDir` contains canonical Markdown inputs; each source is synchronized to a file of the same name under `targetDir`. `requiredSources` is a comma-separated list of expected `.md` filenames. `reportFile` selects the report location (the sample places it under `targetDir`).

Preview prints the complete proposed diff, writes a local `.docs-sync-preview.json` manifest beside the selected configuration, and does not write target Markdown. Review the diff, then apply that exact preview:

```powershell
mvn exec:java "-Dexec.args=--apply .docs-sync-preview.json"
```

For another configuration, add `--config path\to\docs-sync.properties` to either command. The manifest path is resolved relative to that configuration and must be `.docs-sync-preview.json` beside it. Apply rejects a missing, modified, or stale manifest; run preview again after changing the configuration, source files, or targets. The manifest contains file identities and SHA-256 fingerprints, not Markdown bodies. It is ignored by Git and removed after a successful apply.

The sample inputs are in [source/](source). Preview creates `synced-docs/` for its report; target Markdown is written only by apply. Try editing `source/requirements.md`, previewing, reviewing the diff, and applying it. Target files may include human-owned content before or after the `<!-- docs-sync:begin -->` / `<!-- docs-sync:end -->` block; the synchronizer does not overwrite that content.

## Current MVP boundaries

- Manual local execution only. GitHub Actions scheduling or pull-request triggers are a follow-up.
- Markdown files are mirrored deterministically; the tool does not call an LLM or infer requirements.
- Jira and Confluence integrations, automatic commits, and automatic publication are out of scope.
- Missing required source files are reported without deleting or replacing existing target documentation.
- Every changed target requires explicit apply approval until a measurable major-change threshold is defined.
- Configured source and target roots may be absolute or relative to the config file; file paths cannot escape those roots or pass through symlinks.
- Applying changed targets requires a filesystem provider with Java `SecureDirectoryStream` support. This host's Windows provider does not support it, so apply fails closed rather than using a path-based fallback.

See [requirements.md](requirements.md), [docs/architecture.md](docs/architecture.md), [design-review.md](design-review.md), and [docs/impl-plan.md](docs/impl-plan.md) for the capstone artifacts.

## Verification

Java 17 verification used Maven and JUnit 5:

```text
mvn clean verify
BUILD SUCCESS
Tests run: 31, Failures: 0, Errors: 0, Skipped: 2
```

See [docs/verification-report.md](docs/verification-report.md) and [docs/test-evidence.md](docs/test-evidence.md) for the verification matrix and evidence.

The local Windows provider does not support `SecureDirectoryStream`, and symlink creation privileges are unavailable. Those two platform-dependent tests are therefore skipped; the unsupported-provider apply path is verified as fail-closed.

No GitHub Actions workflow is included in the MVP. A workflow was intentionally not added because GitHub Actions automation remains outside the approved requirements.
