package com.svi.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Properties;
import java.util.Set;

public class CorsConfig {
    private static final String SYSTEM_PROPERTY = "cors.config.path";
    private static final String ORIGINS_KEY = "allowed.origins";
    private static final String RECORDS_PATH_KEY = "records.path";

    private final Set<String> allowedOrigins;
    private final String recordsPath;

    public CorsConfig() {
        this(null);
    }

    public CorsConfig(String externalPathOverride) {
        Properties properties = loadProperties(resolveExternalPath(externalPathOverride));
        allowedOrigins = parseOrigins(properties.getProperty(ORIGINS_KEY));
        recordsPath = parseRecordsPath(properties.getProperty(RECORDS_PATH_KEY));
    }

    public Set<String> getAllowedOrigins() {
        return allowedOrigins;
    }

    public String getRecordsPath() {
        return recordsPath;
    }

    public boolean isAllowed(String origin) {
        return origin != null && allowedOrigins.contains(normalizeOrigin(origin));
    }

    public static String normalizeOrigin(String origin) {
        String normalized = origin.trim();
        while (normalized.endsWith("/") && !normalized.endsWith("://")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private Path resolveExternalPath(String override) {
        if (override != null && !override.trim().isEmpty()) {
            return Paths.get(override.trim());
        }
        String configured = System.getProperty(SYSTEM_PROPERTY);
        if (configured != null && !configured.trim().isEmpty()) {
            return Paths.get(configured.trim());
        }
        return Paths.get(System.getProperty("user.dir"), "cors.properties");
    }

    private Properties loadProperties(Path externalPath) {
        if (Files.exists(externalPath)) {
            try (InputStream input = Files.newInputStream(externalPath)) {
                Properties properties = new Properties();
                properties.load(input);
                return properties;
            } catch (IOException e) {
                throw new IllegalStateException("Failed to load CORS configuration from " + externalPath, e);
            }
        }
        try (InputStream input = getClass().getResourceAsStream("/cors.properties")) {
            if (input == null) {
                throw new IllegalStateException("CORS configuration resource not found on classpath: /cors.properties");
            }
            Properties properties = new Properties();
            properties.load(input);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load CORS configuration from classpath: /cors.properties", e);
        }
    }

    private Set<String> parseOrigins(String value) {
        Set<String> origins = new LinkedHashSet<>();
        if (value == null) {
            return Collections.unmodifiableSet(origins);
        }
        for (String part : value.split(",")) {
            String origin = part.trim();
            if (!origin.isEmpty()) {
                origins.add(normalizeOrigin(origin));
            }
        }
        return Collections.unmodifiableSet(origins);
    }

    private String parseRecordsPath(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
