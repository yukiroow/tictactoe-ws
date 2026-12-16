package com.svi.config;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class CorsConfig {
    private final Set<String> allowedOrigins;

    public CorsConfig() {
        this(null);
    }

    public CorsConfig(String allowedOrigins) {
        this.allowedOrigins = parseOrigins(allowedOrigins);
    }

    public Set<String> getAllowedOrigins() {
        return allowedOrigins;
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
}
