package com.svi.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class RecordConfig {
    private static final String SYSTEM_PROPERTY = "records.config.path";
    private static final String RECORDS_PATH_KEY = "records.path";
    private static final String RESOURCE_PATH = "/records.properties";
    private static final String EXTERNAL_FILE_NAME = "records.properties";

    private final String recordsPath;

    public RecordConfig() {
        this(null);
    }

    public RecordConfig(String externalPathOverride) {
        Properties properties = loadProperties(resolveExternalPath(externalPathOverride));
        recordsPath = parseRecordsPath(properties.getProperty(RECORDS_PATH_KEY));
    }

    public String getRecordsPath() {
        return recordsPath;
    }

    private Path resolveExternalPath(String override) {
        if (override != null && !override.trim().isEmpty()) {
            return Paths.get(override.trim());
        }
        String configured = System.getProperty(SYSTEM_PROPERTY);
        if (configured != null && !configured.trim().isEmpty()) {
            return Paths.get(configured.trim());
        }
        return Paths.get(System.getProperty("user.dir"), EXTERNAL_FILE_NAME);
    }

    private Properties loadProperties(Path externalPath) {
        if (Files.exists(externalPath)) {
            try (InputStream input = Files.newInputStream(externalPath)) {
                Properties properties = new Properties();
                properties.load(input);
                return properties;
            } catch (IOException e) {
                throw new IllegalStateException("Failed to load record configuration from " + externalPath, e);
            }
        }
        try (InputStream input = getClass().getResourceAsStream(RESOURCE_PATH)) {
            if (input == null) {
                throw new IllegalStateException("Record configuration resource not found on classpath: " + RESOURCE_PATH);
            }
            Properties properties = new Properties();
            properties.load(input);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load record configuration from classpath: " + RESOURCE_PATH, e);
        }
    }

    private String parseRecordsPath(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
