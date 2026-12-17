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
    private ServletContext servletContext;

    public void init(ServletContext context) {
        if (context == null) {
            throw new IllegalStateException(ErrorMessage.UNEXPECTED_EXCEPTION);
        }

        corsConfig = new CorsConfig(requiredInitParameter(context, "corsAllowedOrigins"));
        recordConfig = new RecordConfig(requiredInitParameter(context, "recordsPath"));
        servletContext = context;

        try {
            ensureRecordsDirectory();
        } catch (IOException e) {
            String message = String.format(ErrorMessage.RECORDS_DIRECTORY_CREATE_FAILED, getRecordsPath());
            throw new IllegalStateException(message, e);
        }

        ensureTempdbFiles();
    }

    public synchronized void ensureTempdbFiles() {
        Path directory = getTempdbPath();
        try {
            Files.createDirectories(directory);
            initializeFile(directory.resolve("players.txt"), getRecordsPath().normalize().resolveSibling("players.txt"));
            initializeFile(directory.resolve("lobbies.txt"), null);
        } catch (IOException e) {
            throw new IllegalStateException("Could not initialize tempdb directory " + directory, e);
        }
    }

    private void initializeFile(Path file, Path previous) throws IOException {
        if (Files.exists(file)) {
            return;
        }
        Path temporary = Files.createTempFile(file.getParent(), file.getFileName().toString(), ".tmp");
        try {
            if (previous != null && Files.exists(previous)) {
                Files.copy(previous, temporary, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } else if (servletContext != null) {
                String resource = "/WEB-INF/tempdb/" + file.getFileName();
                try (InputStream seed = servletContext.getResourceAsStream(resource)) {
                    if (seed != null) {
                        Files.copy(seed, temporary, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
            try {
                Files.move(temporary, file, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                Files.move(temporary, file);
            }
        } finally {
            Files.deleteIfExists(temporary);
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
        ensureTempdbFiles();
        return getTempdbPath().resolve("players.txt");
    }

    public Path getLobbiesPath() {
        ensureTempdbFiles();
        return getTempdbPath().resolve("lobbies.txt");
    }

    private Path getTempdbPath() {
        return getRecordsPath().normalize().resolveSibling("tempdb");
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
