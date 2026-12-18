package com.example.docssync;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class SyncService {
    private static final Logger LOGGER = Logger.getLogger(SyncService.class.getName());
    private static final String BEGIN_MARKER = "<!-- docs-sync:begin -->";
    private static final String END_MARKER = "<!-- docs-sync:end -->";

    SyncResult synchronize(SyncConfig config) throws IOException {
        if (!Files.isDirectory(config.sourceDirectory())) {
            throw new IOException("Source directory does not exist: " + config.sourceDirectory());
        }
        Path sourceDirectory = config.sourceDirectory().toAbsolutePath().normalize();
        Path targetDirectory = config.targetDirectory().toAbsolutePath().normalize();
        if (sourceDirectory.startsWith(targetDirectory) || targetDirectory.startsWith(sourceDirectory)) {
            throw new IOException("Source and target directories must not overlap.");
        }
        Files.createDirectories(config.targetDirectory());
        Path report = config.reportFile().toAbsolutePath().normalize();
        if (report.startsWith(sourceDirectory)) {
            throw new IOException("Report file must not be written inside the source directory: " + report);
        }

        List<Path> sources;
        try (Stream<Path> paths = Files.list(config.sourceDirectory())) {
            sources = paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".md"))
                    .sorted()
                    .collect(Collectors.toList());
        }

        Set<String> discoveredNames = sources.stream()
                .map(path -> path.getFileName().toString())
                .collect(Collectors.toCollection(HashSet::new));
        List<String> missingSources = config.requiredSources().stream()
                .filter(name -> !discoveredNames.contains(name))
                .sorted()
                .collect(Collectors.toList());

        List<SyncResult.FileResult> fileResults = new ArrayList<>();
        List<String> findings = new ArrayList<>();
        for (Path source : sources) {
            String filename = source.getFileName().toString();
            Path target = config.targetDirectory().resolve(filename);
            if (target.toAbsolutePath().normalize().equals(report)) {
                throw new IOException("Report file conflicts with a synchronized target: " + report);
            }
            List<String> fileFindings = new ArrayList<>();
            String sourceContent = Files.readString(source, StandardCharsets.UTF_8);
            validateSource(sourceContent, fileFindings);
            SyncResult.Status status = SyncResult.Status.INVALID;
            if (fileFindings.isEmpty()) {
                status = synchronizeFile(target, sourceContent, fileFindings);
            }
            fileResults.add(new SyncResult.FileResult(filename, status, fileFindings));
            for (String finding : fileFindings) {
                findings.add(filename + ": " + finding);
            }
            LOGGER.info(filename + " " + status.name().toLowerCase(Locale.ROOT));
        }

        SyncResult result = new SyncResult(fileResults, missingSources, findings);
        Files.createDirectories(config.reportFile().toAbsolutePath().normalize().getParent());
        Files.writeString(config.reportFile(), renderReport(result), StandardCharsets.UTF_8);
        LOGGER.info(() -> "Synchronization report written to " + config.reportFile());
        return result;
    }

    private static void validateSource(String content, List<String> findings) {
        if (content.isBlank()) {
            findings.add("Not Found: source content is empty.");
        } else if (content.lines().noneMatch(line -> line.startsWith("# "))) {
            findings.add("Not Found: top-level Markdown title (# ...) is missing.");
        }
        if (content.contains(BEGIN_MARKER) || content.contains(END_MARKER)) {
            findings.add("Source contains a reserved synchronization marker.");
        }
    }

    private static SyncResult.Status synchronizeFile(Path target, String sourceContent, List<String> findings) throws IOException {
        String existing = Files.exists(target) ? Files.readString(target, StandardCharsets.UTF_8) : null;
        String updated;
        try {
            updated = mergeManagedContent(existing, sourceContent);
        } catch (IllegalArgumentException exception) {
            findings.add(exception.getMessage());
            return SyncResult.Status.INVALID;
        }

        if (updated.equals(existing)) {
            return SyncResult.Status.UNCHANGED;
        }
        Files.writeString(target, updated, StandardCharsets.UTF_8);
        return SyncResult.Status.UPDATED;
    }

    static String mergeManagedContent(String existing, String sourceContent) {
        String normalizedSource = sourceContent.strip();
        String managedBlock = BEGIN_MARKER + System.lineSeparator() + System.lineSeparator()
                + normalizedSource + System.lineSeparator() + System.lineSeparator() + END_MARKER;
        if (existing == null) {
            return managedBlock + System.lineSeparator();
        }

        int begin = existing.indexOf(BEGIN_MARKER);
        int end = existing.indexOf(END_MARKER);
        if (begin < 0 && end < 0) {
            String separator = existing.isEmpty() || existing.endsWith("\n") || existing.endsWith("\r") ? "" : System.lineSeparator();
            return existing + separator + (separator.isEmpty() && !existing.isEmpty() ? System.lineSeparator() : "")
                    + managedBlock + System.lineSeparator();
        }
        if (begin < 0 || end < 0 || end < begin
                || existing.indexOf(BEGIN_MARKER, begin + BEGIN_MARKER.length()) >= 0
                || existing.indexOf(END_MARKER, end + END_MARKER.length()) >= 0) {
            throw new IllegalArgumentException("Target has malformed or duplicate synchronization markers.");
        }

        int contentStart = begin + BEGIN_MARKER.length();
        int contentEnd = end;
        String currentManagedContent = existing.substring(contentStart, contentEnd)
                .replaceFirst("^\\R*", "")
                .replaceFirst("\\R*$", "");
        String replacement = System.lineSeparator() + System.lineSeparator()
                + normalizedSource + System.lineSeparator() + System.lineSeparator();
        if (currentManagedContent.equals(normalizedSource)) {
            return existing;
        }
        return existing.substring(0, contentStart) + replacement + existing.substring(contentEnd);
    }

    private static String renderReport(SyncResult result) {
        StringBuilder report = new StringBuilder("# Documentation Sync Report\n\n");
        report.append("- Generated: ").append(Instant.now()).append('\n');
        report.append("- Updated: ").append(countStatus(result, SyncResult.Status.UPDATED)).append('\n');
        report.append("- Unchanged: ").append(countStatus(result, SyncResult.Status.UNCHANGED)).append('\n');
        report.append("- Invalid: ").append(countStatus(result, SyncResult.Status.INVALID)).append("\n\n");
        report.append("## Files\n\n");
        if (result.files().isEmpty()) {
            report.append("Not Found: no Markdown source files were found.\n");
        } else {
            report.append("| Source | Status | Findings |\n| --- | --- | --- |\n");
            for (SyncResult.FileResult file : result.files()) {
                String fileFindings = file.findings().isEmpty()
                        ? "None"
                        : String.join("<br>", file.findings());
                report.append("| ").append(file.filename()).append(" | ").append(file.status())
                        .append(" | ").append(fileFindings).append(" |\n");
            }
        }
        report.append("\n## Required Sources\n\n");
        if (result.missingSources().isEmpty()) {
            report.append("All required source files were found.\n");
        } else {
            for (String missing : result.missingSources()) {
                report.append("- ").append(missing).append(": **Not Found**\n");
            }
        }
        if (!result.findings().isEmpty()) {
            report.append("\n## Validation Findings\n\n");
            for (String finding : result.findings()) {
                report.append("- ").append(finding).append('\n');
            }
        }
        return report.toString();
    }

    private static long countStatus(SyncResult result, SyncResult.Status status) {
        return result.files().stream().filter(file -> file.status().equals(status)).count();
    }
}
