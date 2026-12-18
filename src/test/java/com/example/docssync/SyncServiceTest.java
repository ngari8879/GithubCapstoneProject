package com.example.docssync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SyncServiceTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void firstSyncAppendsManagedContentWithoutReplacingExistingDocumentation() throws Exception {
        Path sourceDirectory = Files.createDirectory(temporaryDirectory.resolve("source"));
        Path targetDirectory = Files.createDirectory(temporaryDirectory.resolve("target"));
        Files.writeString(sourceDirectory.resolve("story.md"), "# Story\n\nCanonical content.");
        Path target = targetDirectory.resolve("story.md");
        Files.writeString(target, "# Maintainer Notes\n\nKeep this text.");
        SyncConfig config = new SyncConfig(sourceDirectory, targetDirectory,
                targetDirectory.resolve("report.md"), List.of("story.md"));

        SyncResult result = new SyncService().synchronize(config);
        String updated = Files.readString(target);

        assertEquals(SyncResult.Status.UPDATED, result.files().get(0).status());
        assertTrue(updated.startsWith("# Maintainer Notes\n\nKeep this text."));
        assertTrue(updated.contains("<!-- docs-sync:begin -->"));
        assertTrue(updated.contains("# Story\n\nCanonical content."));
    }

    @Test
    void synchronizesChangedSourceAndPreservesHumanContent() throws Exception {
        Path sourceDirectory = Files.createDirectory(temporaryDirectory.resolve("source"));
        Path targetDirectory = Files.createDirectory(temporaryDirectory.resolve("target"));
        Files.writeString(sourceDirectory.resolve("requirements.md"), "# Requirements\n\nUpdated source.");
        Path target = targetDirectory.resolve("requirements.md");
        Files.writeString(target, "Human introduction.\n\n<!-- docs-sync:begin -->\n\nOld text.\n\n"
                + "<!-- docs-sync:end -->\n\nHuman conclusion.\n");
        SyncConfig config = new SyncConfig(sourceDirectory, targetDirectory,
                targetDirectory.resolve("report.md"), List.of("requirements.md"));

        SyncResult result = new SyncService().synchronize(config);
        String updated = Files.readString(target);

        assertEquals(SyncResult.Status.UPDATED, result.files().get(0).status());
        assertTrue(updated.startsWith("Human introduction."));
        assertTrue(updated.contains("# Requirements\n\nUpdated source."));
        assertTrue(updated.endsWith("Human conclusion.\n"));
    }

    @Test
    void unchangedSourceDoesNotRewriteTargetAndMissingRequiredSourceIsReported() throws Exception {
        Path sourceDirectory = Files.createDirectory(temporaryDirectory.resolve("source"));
        Path targetDirectory = Files.createDirectory(temporaryDirectory.resolve("target"));
        Files.writeString(sourceDirectory.resolve("story.md"), "# Story\n\nCurrent.");
        SyncConfig config = new SyncConfig(sourceDirectory, targetDirectory,
                targetDirectory.resolve("report.md"), List.of("story.md", "architecture.md"));
        SyncService service = new SyncService();

        service.synchronize(config);
        Path target = targetDirectory.resolve("story.md");
        var originalTimestamp = Files.getLastModifiedTime(target);
        SyncResult secondRun = service.synchronize(config);

        assertEquals(SyncResult.Status.UNCHANGED, secondRun.files().get(0).status());
        assertEquals(List.of("architecture.md"), secondRun.missingSources());
        assertEquals(originalTimestamp, Files.getLastModifiedTime(target));
        assertTrue(Files.readString(targetDirectory.resolve("report.md")).contains("architecture.md: **Not Found**"));
        assertFalse(Files.exists(targetDirectory.resolve("architecture.md")));
    }

    @Test
    void invalidSourceIsReportedWithoutOverwritingExistingTarget() throws Exception {
        Path sourceDirectory = Files.createDirectory(temporaryDirectory.resolve("source"));
        Path targetDirectory = Files.createDirectory(temporaryDirectory.resolve("target"));
        Files.writeString(sourceDirectory.resolve("story.md"), "No heading here.");
        Path target = targetDirectory.resolve("story.md");
        Files.writeString(target, "Existing valid documentation.");
        SyncConfig config = new SyncConfig(sourceDirectory, targetDirectory,
                targetDirectory.resolve("report.md"), List.of("story.md"));

        SyncResult result = new SyncService().synchronize(config);

        assertEquals(SyncResult.Status.INVALID, result.files().get(0).status());
        assertTrue(Files.readString(target).contains("Existing valid documentation."));
        assertTrue(Files.readString(targetDirectory.resolve("report.md")).contains("top-level Markdown title"));
    }

    @Test
    void malformedTargetMarkersAreNotOverwritten() throws Exception {
        Path sourceDirectory = Files.createDirectory(temporaryDirectory.resolve("source"));
        Path targetDirectory = Files.createDirectory(temporaryDirectory.resolve("target"));
        Files.writeString(sourceDirectory.resolve("story.md"), "# Story\n\nCurrent.");
        Path target = targetDirectory.resolve("story.md");
        Files.writeString(target, "Human content\n<!-- docs-sync:begin -->\nunfinished");
        SyncConfig config = new SyncConfig(sourceDirectory, targetDirectory,
                targetDirectory.resolve("report.md"), List.of("story.md"));

        SyncResult result = new SyncService().synchronize(config);

        assertEquals(SyncResult.Status.INVALID, result.files().get(0).status());
        assertTrue(Files.readString(target).contains("unfinished"));
        assertTrue(result.files().get(0).findings().get(0).contains("malformed"));
    }

    @Test
    void rejectsOverlappingSourceAndTargetDirectories() throws Exception {
        Path sourceDirectory = Files.createDirectory(temporaryDirectory.resolve("shared"));
        Path targetDirectory = Files.createDirectory(sourceDirectory.resolve("nested-target"));
        SyncConfig config = new SyncConfig(sourceDirectory, targetDirectory,
                temporaryDirectory.resolve("report.md"), List.of());

        assertThrows(IOException.class, () -> new SyncService().synchronize(config));
    }
}
