package com.svi.config;

import com.svi.constant.ErrorMessage;
import com.svi.exceptions.RecordReadException;
import com.svi.exceptions.RecordWriteException;

import javax.enterprise.context.ApplicationScoped;
import javax.servlet.ServletContext;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@ApplicationScoped
public class AppConfig {
    public static final String FILE_EXTENSION = ".txt";

    private CorsConfig corsConfig;
    private RecordConfig recordConfig;

    public void init(ServletContext context) {
        if (context == null) {
            throw new IllegalStateException(ErrorMessage.UNEXPECTED_EXCEPTION);
        }

        corsConfig = new CorsConfig(requiredInitParameter(context, "corsAllowedOrigins"));
        recordConfig = new RecordConfig(requiredInitParameter(context, "recordsPath"));

        try {
            ensureRecordsDirectory();
        } catch (IOException e) {
            String message = String.format(ErrorMessage.RECORDS_DIRECTORY_CREATE_FAILED, getRecordsPath());
            throw new IllegalStateException(message, e);
        }

        initializeFile(context, getPlayersPath(), getRecordsPath().normalize().resolveSibling("players.txt"));
        initializeFile(context, getLobbiesPath(), null);
    }

    private void initializeFile(ServletContext context, Path file, Path previous) {
        if (Files.exists(file)) {
            return;
        }
        String resource = "/WEB-INF/tempdb/" + file.getFileName();
        try {
            Files.createDirectories(file.getParent());
            if (previous != null && Files.exists(previous)) {
                Files.copy(previous, file);
                return;
            }
            try (InputStream seed = context.getResourceAsStream(resource)) {
                if (seed == null) {
                    throw new IOException("Missing " + resource);
                }
                Files.copy(seed, file);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not initialize " + file, e);
        }
    }

    private String requiredInitParameter(ServletContext context, String name) {
        String value = context.getInitParameter(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(String.format(ErrorMessage.MISSING_CONFIG_PARAMETER, name));
        }
        return value.trim();
    }

    public Path getRecordsPath() {
        return recordConfig.getRecordsPath();
    }

    public Path getPlayersPath() {
        return getRecordsPath().normalize().resolveSibling("tempdb").resolve("players.txt");
    }

    public Path getLobbiesPath() {
        return getPlayersPath().resolveSibling("lobbies.txt");
    }

    private void ensureRecordsDirectory() throws IOException {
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
        return corsConfig.isAllowed(origin);
    }
}
