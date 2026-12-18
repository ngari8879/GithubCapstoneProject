# Requirements

## User story

As a software developer, QA engineer, or technical lead, I want local Markdown user stories, requirements, architecture, and implementation details synchronized into project documentation, so that documentation remains current and gaps are visible without erasing valid human-authored content.

## Functional requirements

1. Read Markdown files from a configurable local source directory.
2. Detect changes by comparing the source content with the managed section in its target file.
3. Synchronize changed inputs to same-named Markdown files in a configurable target directory.
4. Update only synchronizer-managed content; preserve all content outside managed markers.
5. Report missing configured source files as `Not Found` and leave existing targets untouched.
6. Validate source files for non-empty content, a top-level title, and reserved marker misuse; ensure the synchronized managed section matches its source.
7. Generate a Markdown report listing each file status, validation findings, and missing required inputs.
8. Log synchronization outcomes and provide a non-zero process exit code for validation findings or operational failures.
9. Run manually for the MVP. Human approval is required before major documentation changes; automation must not publish or commit changes.

## Non-functional requirements

- Use Java 17, Maven, and JUnit 5.
- Operate locally without external services or sending source content to third parties.
- Use UTF-8 and deterministic file ordering.
- Keep existing valid documentation and avoid rewriting unchanged targets.
- Surface configuration and filesystem errors rather than silently treating them as success.
- MVP completeness checks are structural (required files, content, and title); semantic cross-document consistency is deferred.

## Out of scope

Jira and Confluence integrations, AI-generated summaries, automatic commits, and GitHub Actions automation are deferred.
