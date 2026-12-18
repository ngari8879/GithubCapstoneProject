# Automated Documentation Sync

A Java 17 command-line MVP that synchronizes local Markdown source files into a documentation folder. It updates only content between managed markers, leaving surrounding human-authored documentation intact. Missing required source files and basic Markdown quality issues are listed as `Not Found` or validation findings in the generated report.

## Run

Requirements: Java 17 and Maven.

```powershell
mvn test
mvn exec:java
```

By default, the application reads `docs-sync.properties` from the project root. To use another configuration:

```powershell
mvn exec:java "-Dexec.args=--config path\to\docs-sync.properties"
```

The configuration paths are relative to the configuration file. `sourceDir` contains canonical Markdown inputs; each source is synchronized to a file of the same name under `targetDir`. `requiredSources` is a comma-separated list of expected `.md` filenames. `reportFile` selects the report location (the sample places it under `targetDir`).

The sample inputs are in [source/](source). Running the command creates `synced-docs/` and its report. Try editing `source/requirements.md` and running the command again; the report shows which files changed. Target files may include human-owned content before or after the `<!-- docs-sync:begin -->` / `<!-- docs-sync:end -->` block; the synchronizer does not overwrite that content.

## Current MVP boundaries

- Manual local execution only. GitHub Actions scheduling or pull-request triggers are a follow-up.
- Markdown files are mirrored deterministically; the tool does not call an LLM or infer requirements.
- Jira and Confluence integrations, automatic commits, and automatic publication are out of scope.
- Missing required source files are reported without deleting or replacing existing target documentation.

See [requirements.md](requirements.md), [architecture.md](architecture.md), [design-review.md](design-review.md), and [impl-plan.md](impl-plan.md) for the capstone artifacts.
