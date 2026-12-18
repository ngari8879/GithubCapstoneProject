package com.example.docssync;

import java.util.List;

record SyncResult(List<FileResult> files, List<String> missingSources, List<String> findings) {
    SyncResult {
        files = List.copyOf(files);
        missingSources = List.copyOf(missingSources);
        findings = List.copyOf(findings);
    }

    boolean hasFindings() {
        return !missingSources.isEmpty() || !findings.isEmpty();
    }

    enum Status {
        UPDATED,
        UNCHANGED,
        INVALID
    }

    record FileResult(String filename, Status status, List<String> findings) {
        FileResult {
            findings = List.copyOf(findings);
        }
    }
}
