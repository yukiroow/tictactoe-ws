package com.svi.config;

import com.svi.constant.ErrorMessage;

import javax.enterprise.context.ApplicationScoped;
import javax.servlet.ServletContext;

@ApplicationScoped
public class AppConfig {
    private CorsConfig corsConfig;
    private RecordConfig recordConfig;

    public void init(ServletContext context) {
        if (context == null) {
            throw new IllegalStateException(ErrorMessage.UNEXPECTED_EXCEPTION);
        }

        corsConfig = new CorsConfig(requiredInitParameter(context, "corsAllowedOrigins"));
        recordConfig = new RecordConfig(requiredInitParameter(context, "recordsPath"));
    }

    private String requiredInitParameter(ServletContext context, String name) {
        String value = context.getInitParameter(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(String.format(ErrorMessage.MISSING_CONFIG_PARAMETER, name));
        }
        return value.trim();
    }

    public RecordConfig getRecordConfig() {
        return recordConfig;
    }

    public boolean isOriginAllowed(String origin) {
        return corsConfig.isAllowed(origin);
    }
}
