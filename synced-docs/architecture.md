<!-- docs-sync:begin -->

# Architecture Source

## Components

- Java CLI loads a relative-path properties configuration.
- Synchronization service validates Markdown and updates only a managed marker block in same-named target files.
- A Markdown report lists file outcomes, missing required sources, and validation findings.
- JUnit 5 tests cover synchronization, preservation, unchanged inputs, and error conditions.

## Data flow

Local Markdown sources -> input validation -> managed-block merge -> target Markdown and sync report.

## Decisions

The MVP is deterministic, local, manually invoked, and does not commit or publish documentation. Human-authored text outside managed blocks is retained.

<!-- docs-sync:end -->
