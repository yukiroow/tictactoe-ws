package com.svi.config;

import com.svi.constant.ErrorMessage;
import com.svi.exceptions.RecordReadException;
import com.svi.exceptions.RecordWriteException;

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

        corsConfig = new CorsConfig(requiredInitParameter(context, "corsAllowedOrigins"));
        recordConfig = new RecordConfig(requiredInitParameter(context, "recordsPath"));

        context.setAttribute(CONTEXT_ATTRIBUTE_NAME, this);
        try {
            ensureRecordsDirectory();
        } catch (IOException e) {
            String message = String.format(ErrorMessage.RECORDS_DIRECTORY_CREATE_FAILED, getRecordsPath());
            throw new IllegalStateException(message, e);
        }
    }

    private String requiredInitParameter(ServletContext context, String name) {
        String value = context.getInitParameter(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(String.format(ErrorMessage.MISSING_CONFIG_PARAMETER, name));
        }
        return value;
    }

    public Path getRecordsPath() {
        String configuredRecordsPath = recordConfig().getRecordsPath();
        Path configured = Paths.get(configuredRecordsPath == null ? "records" : configuredRecordsPath);
        if (configured.isAbsolute()) {
            return configured;
        }
        String instanceRoot = System.getProperty("com.sun.aas.instanceRoot");
        Path base = Paths.get(instanceRoot);
        return base.resolve(configured);
    }

    public void ensureRecordsDirectory() throws IOException {
        Files.createDirectories(getRecordsPath());
    }

    public void ensureRecordsDirectoryForRead() {
        try {
            ensureRecordsDirectory();
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.RECORDS_DIRECTORY_CREATE_FAILED,
                    getRecordsPath()), e);
        }
    }

    public void ensureRecordsDirectoryForWrite() {
        try {
            ensureRecordsDirectory();
        } catch (IOException e) {
            throw new RecordWriteException(String.format(ErrorMessage.RECORDS_DIRECTORY_CREATE_FAILED,
                    getRecordsPath()), e);
        }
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
