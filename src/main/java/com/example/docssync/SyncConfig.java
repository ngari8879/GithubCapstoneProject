package com.example.docssync;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

record SyncConfig(Path sourceDirectory, Path targetDirectory, Path reportFile, List<String> requiredSources) {
    static SyncConfig load(Path configFile) throws IOException {
        Path absoluteConfig = configFile.toAbsolutePath().normalize();
        if (!Files.isRegularFile(absoluteConfig)) {
            throw new IOException("Configuration file does not exist: " + absoluteConfig);
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(absoluteConfig)) {
            properties.load(input);
        }

        Path baseDirectory = absoluteConfig.getParent();
        Path sourceDirectory = resolveRequiredPath(properties, "sourceDir", baseDirectory);
        Path targetDirectory = resolveRequiredPath(properties, "targetDir", baseDirectory);
        Path reportFile = resolveRequiredPath(properties, "reportFile", baseDirectory);
        List<String> requiredSources = Arrays.stream(properties.getProperty("requiredSources", "").split(","))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .peek(SyncConfig::validateMarkdownFilename)
                .collect(Collectors.toUnmodifiableList());

        return new SyncConfig(sourceDirectory, targetDirectory, reportFile, requiredSources);
    }

    private static Path resolveRequiredPath(Properties properties, String key, Path baseDirectory) throws IOException {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IOException("Missing required configuration property: " + key);
        }
        Path path = Path.of(value.trim());
        return (path.isAbsolute() ? path : baseDirectory.resolve(path)).normalize();
    }

    private static void validateMarkdownFilename(String filename) {
        Path path = Path.of(filename);
        if (!filename.endsWith(".md") || path.getNameCount() != 1
                || filename.equals(".") || filename.equals("..")) {
            throw new IllegalArgumentException("Required source must be a plain .md filename: " + filename);
        }
    }
}
