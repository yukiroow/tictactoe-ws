package com.svi.config;

import java.nio.file.Path;
import java.nio.file.Paths;

public class RecordConfig {
    private final Path recordsPath;

    public RecordConfig(String value) {
        Path configured = Paths.get(value);
        if (configured.isAbsolute()) {
            recordsPath = configured;
            return;
        }

        String root = System.getProperty("com.sun.aas.instanceRoot");
        if (root == null || root.trim().isEmpty()) {
            throw new IllegalStateException("Relative recordsPath requires com.sun.aas.instanceRoot");
        }
        recordsPath = Paths.get(root).resolve(configured);
    }

    public Path getRecordsPath() {
        return recordsPath;
    }
}
