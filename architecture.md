# Architecture

## Recommendation

Use a small Java 17 command-line application with no runtime dependencies. The source Markdown is canonical. A properties file configures source and target directories, required source filenames, and the report name. For every `.md` source, the application synchronizes its body into the same-named target file inside a managed marker block. Human-maintained content outside that block remains unchanged.

## Components

| Component | Responsibility |
| --- | --- |
| `SyncApplication` | Parse the optional config argument, invoke synchronization, print a summary, and return a failing process status for findings or operational errors. |
| `SyncConfig` | Load and validate properties; resolve paths relative to the config file. |
| `SyncService` | Discover source Markdown in stable order, validate inputs, merge managed blocks, write changed targets and report, and log outcomes. |
| `SyncResult` | Carry per-file statuses and findings to the CLI and report renderer. |
| JUnit 5 tests | Verify marker merging, preservation, missing-source reporting, and validation behavior using temporary directories. |

## Data flow

```text
CLI args -> SyncConfig -> source/*.md -> validation -> managed-block merge -> target/*.md
                                                   \-> SyncResult -> sync-report.md + logs
```

The synchronization format uses `<!-- docs-sync:begin -->` and `<!-- docs-sync:end -->`. On first sync, the managed block is appended to an existing target or created in a new target. On later syncs, only the enclosed text is replaced. Malformed target markers and reserved markers in source content are reported as validation errors instead of being overwritten.

## Decisions and trade-offs

- A deterministic local mirror is safer for the MVP than inventing generated content or relying on an external model.
- One target per source keeps ownership and change detection easy to understand.
- Missing required source files appear in the report; their targets are never deleted.
- Human approval is a process requirement: this tool prepares local changes but does not publish or commit them.
- GitHub Actions can later invoke the same CLI after credentials, review gates, and workflow permissions are agreed.
