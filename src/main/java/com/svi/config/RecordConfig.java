package com.svi.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

public class RecordConfig {
    public static final String FILE_EXTENSION = ".txt";
    private static final String PLAYERS_FILE = "players.txt";
    private static final String LOBBIES_FILE = "lobbies.txt";
    private static final String TEMPDB = "tempdb";

    private final Path recordsPath;

    public RecordConfig(String value) {
        Path configured = Paths.get(value);
        if (configured.isAbsolute()) {
            recordsPath = configured;
            return;
        }

        String root = System.getProperty("com.sun.aas.instanceRoot");
        if (root == null || root.trim().isEmpty()) {
            throw new IllegalStateException("Relative recordsPath requires com.sun.aas.instanceRoot");
        }
        recordsPath = Paths.get(root).resolve(configured);
    }

    public Path getRecordsPath() {
        return recordsPath;
    }

    public Path getRecordPath(UUID id) {
        return recordsPath.resolve(id + FILE_EXTENSION);
    }

    public Path getTempdbPath() {
        return recordsPath.normalize().resolveSibling(TEMPDB);
    }

    public Path getPlayersPath() {
        return getTempdbPath().resolve(PLAYERS_FILE);
    }

    public Path getLegacyPlayersPath() {
        return recordsPath.normalize().resolveSibling(PLAYERS_FILE);
    }

    public Path getLobbiesPath() {
        return getTempdbPath().resolve(LOBBIES_FILE);
    }
}
