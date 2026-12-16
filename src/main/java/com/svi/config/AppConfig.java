package com.svi.config;

import com.svi.constant.ErrorMessage;

import javax.annotation.Resource;
import javax.enterprise.context.ApplicationScoped;
import javax.servlet.ServletContext;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

@ApplicationScoped
public class AppConfig {
    public static final String FILE_EXTENSION = ".txt";
    public static final String CONTEXT_ATTRIBUTE_NAME = "appConfig";

    @Resource(name = "recordsPath")
    private String recordsPath;

    private volatile CorsConfig corsConfig;
    private volatile RecordConfig recordConfig;

    public synchronized void init(ServletContext context) {
        String corsConfigPath = context == null ? null : context.getInitParameter("corsConfigPath");
        corsConfig = new CorsConfig(corsConfigPath);
        String recordsConfigPath = context == null ? null : context.getInitParameter("recordsConfigPath");
        recordConfig = new RecordConfig(recordsConfigPath);
        if (context != null) {
            context.setAttribute(CONTEXT_ATTRIBUTE_NAME, this);
        }
        try {
            ensureRecordsDirectory();
        } catch (IOException e) {
            String message = String.format(ErrorMessage.RECORDS_DIRECTORY_CREATE_FAILED, getRecordsPath());
            throw new IllegalStateException(message, e);
        }
    }

    public Path getRecordsPath() {
        String externalRecordsPath = recordConfig().getRecordsPath();
        if (externalRecordsPath != null) {
            return Paths.get(externalRecordsPath);
        }
        return Paths.get(recordsPath == null ? "records" : recordsPath);
    }

    public Set<String> getAllowedOrigins() {
        return corsConfig().getAllowedOrigins();
    }

    public boolean isOriginAllowed(String origin) {
        return corsConfig().isAllowed(origin);
    }

    public void ensureRecordsDirectory() throws IOException {
        Files.createDirectories(getRecordsPath());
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
