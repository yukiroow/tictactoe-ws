package com.svi.config;

import com.svi.constant.ErrorMessage;

import javax.enterprise.context.ApplicationScoped;
import javax.servlet.ServletContext;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@ApplicationScoped
public class AppConfig {
    public static final String FILE_EXTENSION = ".txt";
    public static final String CONTEXT_ATTRIBUTE_NAME = "appConfig";

    private volatile CorsConfig corsConfig;
    private volatile RecordConfig recordConfig;

    public synchronized void init(ServletContext context) {
        if (context == null) {
            throw new IllegalStateException(ErrorMessage.UNEXPECTED_EXCEPTION);
        }

        String corsAllowedOrigins = context.getInitParameter("corsAllowedOrigins");
        corsConfig = new CorsConfig(corsAllowedOrigins);
        String recordsPath = context.getInitParameter("recordsPath");
        recordConfig = new RecordConfig(recordsPath);

        context.setAttribute(CONTEXT_ATTRIBUTE_NAME, this);
        try {
            ensureRecordsDirectory();
        } catch (IOException e) {
            String message = String.format(ErrorMessage.RECORDS_DIRECTORY_CREATE_FAILED, getRecordsPath());
            throw new IllegalStateException(message, e);
        }
    }

    public Path getRecordsPath() {
        String configuredRecordsPath = recordConfig().getRecordsPath();
        if (configuredRecordsPath != null) {
            return Paths.get(configuredRecordsPath);
        }
        return Paths.get("records");
    }

    public void ensureRecordsDirectory() throws IOException {
        Files.createDirectories(getRecordsPath());
    }

    public boolean isOriginAllowed(String origin) {
        return corsConfig().isAllowed(origin);
    }

    private RecordConfig recordConfig() {
        RecordConfig current = recordConfig;
        if (current == null) {
            synchronized (this) {
                if (recordConfig == null) {
                    recordConfig = new RecordConfig(null);
                }
                current = recordConfig;
            }
        }

        return current;
    }

    private CorsConfig corsConfig() {
        CorsConfig current = corsConfig;
        if (current == null) {
            synchronized (this) {
                if (corsConfig == null) {
                    corsConfig = new CorsConfig(null);
                }
                current = corsConfig;
            }
        }
        return current;
    }
}
