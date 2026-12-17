package com.svi.config;

import com.svi.constant.ErrorMessage;
import com.svi.exceptions.RecordReadException;
import com.svi.exceptions.RecordWriteException;

import javax.enterprise.context.ApplicationScoped;
import javax.servlet.ServletContext;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@ApplicationScoped
public class StorageInitializer {
    private static final String SEED_DIRECTORY = "/WEB-INF/tempdb/";

    private RecordConfig config;
    private ServletContext servletContext;

    public void init(RecordConfig config, ServletContext context) {
        this.config = config;
        this.servletContext = context;
        try {
            ensureRecordsDirectory();
            ensureTempdbFiles();
        } catch (IOException e) {
            throw new IllegalStateException("Could not initialize storage for " + config.getRecordsPath(), e);
        }
    }

    public Path ensurePlayersFile() {
        ensureTempdbFiles();
        return config.getPlayersPath();
    }

    public Path ensureLobbiesFile() {
        ensureTempdbFiles();
        return config.getLobbiesPath();
    }

    private synchronized void ensureTempdbFiles() {
        Path directory = config.getTempdbPath();
        try {
            Files.createDirectories(directory);
            initializeFile(config.getPlayersPath(), config.getLegacyPlayersPath());
            initializeFile(config.getLobbiesPath(), null);
        } catch (IOException e) {
            throw new RecordWriteException("Could not initialize tempdb directory " + directory, e);
        }
    }

    private void initializeFile(Path file, Path previous) throws IOException {
        if (Files.exists(file)) {
            return;
        }
        Path temporary = Files.createTempFile(file.getParent(), file.getFileName().toString(), ".tmp");
        try {
            if (previous != null && Files.exists(previous)) {
                Files.copy(previous, temporary, StandardCopyOption.REPLACE_EXISTING);
            } else {
                String resource = SEED_DIRECTORY + file.getFileName();
                try (InputStream seed = servletContext.getResourceAsStream(resource)) {
                    if (seed != null) {
                        Files.copy(seed, temporary, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, file);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void ensureRecordsDirectory() throws IOException {
        Files.createDirectories(config.getRecordsPath());
    }

    public void ensureRecordsDirectoryForRead() {
        try {
            ensureRecordsDirectory();
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.RECORDS_DIRECTORY_CREATE_FAILED,
                    config.getRecordsPath()), e);
        }
    }

    public void ensureRecordsDirectoryForWrite() {
        try {
            ensureRecordsDirectory();
        } catch (IOException e) {
            throw new RecordWriteException(String.format(ErrorMessage.RECORDS_DIRECTORY_CREATE_FAILED,
                    config.getRecordsPath()), e);
        }
    }
}
