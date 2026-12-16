package com.svi.config;

public class RecordConfig {
    private final String recordsPath;

    public RecordConfig() {
        this(null);
    }

    public RecordConfig(String recordsPath) {
        this.recordsPath = parseRecordsPath(recordsPath);
    }

    public String getRecordsPath() {
        return recordsPath;
    }

    private String parseRecordsPath(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
