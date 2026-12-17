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

        Path players = getPlayersPath();
        if (Files.exists(players)) {
            return;
        }
        try {
            Files.createDirectories(players.getParent());
            Path previous = getRecordsPath().normalize().resolveSibling("players.txt");
            if (Files.exists(previous)) {
                Files.copy(previous, players);
                return;
            }
            try (InputStream seed = context.getResourceAsStream("/WEB-INF/tempdb/players.txt")) {
                if (seed == null) {
                    throw new IOException("Missing /WEB-INF/tempdb/players.txt");
                }
                Files.copy(seed, players);
            }
        } catch (IOException e) {
            throw new IllegalStateException(String.format(ErrorMessage.PLAYER_RECORD_WRITE_FAILED, players), e);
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
