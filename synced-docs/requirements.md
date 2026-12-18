<!-- docs-sync:begin -->

# Product Requirements

## Functional scope

- Read local Markdown sources and synchronize same-named documentation files.
- Detect changes, preserve content outside managed sections, and report missing required sources as `Not Found`.
- Validate source completeness and consistency and write a synchronization report and logs.
- Run manually in the MVP; do not commit or publish automatically.

## Quality attributes

- Java 17, Maven, JUnit 5; local-only processing with UTF-8.
- Preserve valid documentation, report errors, and avoid rewriting unchanged files.

## Deferred scope

GitHub Actions automation, Jira, Confluence, semantic validation, and AI-generated content.

<!-- docs-sync:end -->
