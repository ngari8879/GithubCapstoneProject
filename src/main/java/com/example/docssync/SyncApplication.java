package com.example.docssync;

import java.io.IOException;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class SyncApplication {
    private static final Logger LOGGER = Logger.getLogger(SyncApplication.class.getName());

    private SyncApplication() {
    }

    public static void main(String[] args) {
        int exitCode;
        try {
            exitCode = run(args);
        } catch (IOException | IllegalArgumentException exception) {
            LOGGER.log(Level.SEVERE, exception.getMessage(), exception);
            exitCode = 1;
        }
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    static int run(String[] args) throws IOException {
        Path configFile = parseConfigPath(args);
        SyncConfig config = SyncConfig.load(configFile);
        SyncResult result = new SyncService().synchronize(config);
        long updated = result.files().stream().filter(file -> file.status() == SyncResult.Status.UPDATED).count();
        long unchanged = result.files().stream().filter(file -> file.status() == SyncResult.Status.UNCHANGED).count();
        long invalid = result.files().stream().filter(file -> file.status() == SyncResult.Status.INVALID).count();
        System.out.printf("Documentation sync complete: %d updated, %d unchanged, %d invalid, %d missing required.%n",
                updated, unchanged, invalid, result.missingSources().size());
        return result.hasFindings() ? 2 : 0;
    }

    private static Path parseConfigPath(String[] args) {
        if (args.length == 0) {
            return Path.of("docs-sync.properties");
        }
        if (args.length == 2 && args[0].equals("--config") && !args[1].isBlank()) {
            return Path.of(args[1]);
        }
        throw new IllegalArgumentException("Usage: SyncApplication [--config <path>]");
    }
}
