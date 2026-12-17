package com.svi.repository.impl;

import com.svi.config.AppConfig;
import com.svi.constant.ErrorMessage;
import com.svi.exceptions.RecordNotFoundException;
import com.svi.exceptions.RecordReadException;
import com.svi.exceptions.RecordWriteException;
import com.svi.model.Player;
import com.svi.repository.PlayerRepository;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

@ApplicationScoped
public class PlayerRepositoryImpl implements PlayerRepository {
    private final AppConfig appConfig;

    @Inject
    public PlayerRepositoryImpl(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    @Override
    public synchronized Player findOrCreatePlayer(String playerName) {
        for (Map.Entry<UUID, String> entry : readPlayerNames().entrySet()) {
            if (entry.getValue().equals(playerName)) {
                return new Player(entry.getKey(), playerName);
            }
        }

        Path filePath = appConfig.getPlayersPath();
        UUID playerId = UUID.randomUUID();
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.APPEND)) {
            writer.write(playerId + "," + playerName);
            writer.newLine();
        } catch (IOException e) {
            throw new RecordWriteException(String.format(ErrorMessage.PLAYER_RECORD_WRITE_FAILED, filePath), e);
        }
        return new Player(playerId, playerName);
    }

    private synchronized Map<UUID, String> readPlayerNames() {
        Map<UUID, String> names = new LinkedHashMap<>();
        Path filePath = appConfig.getPlayersPath();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] fields = line.split(",", -1);
                if (fields.length != 2 || fields[1].trim().isEmpty()) {
                    throw new IllegalArgumentException(ErrorMessage.INVALID_PLAYER_RECORD);
                }
                names.put(UUID.fromString(fields[0]), fields[1]);
            }
        } catch (IllegalArgumentException e) {
            throw new RecordReadException(ErrorMessage.INVALID_PLAYER_RECORD, e);
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.PLAYER_RECORD_READ_FAILED, filePath), e);
        }

        return names;
    }

    @Override
    public List<Player> getPlayers() {
        List<Player> players = new ArrayList<>();
        Map<UUID, String> names = Files.notExists(appConfig.getPlayersPath())
                ? Collections.emptyMap() : readPlayerNames();

        appConfig.ensureRecordsDirectoryForRead();

        try (Stream<Path> files = Files.list(appConfig.getRecordsPath())) {
            files.forEach(file -> {
                Player player = toPlayer(file, names);
                if (player != null) {
                    players.add(player);
                }
            });
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.RECORDS_DIRECTORY_READ_FAILED,
                    appConfig.getRecordsPath()), e);
        }
        return players;
    }

    @Override
    public List<UUID> getPlayerGames(UUID playerId) {
        Path filePath = appConfig.getRecordsPath()
                .resolve(playerId.toString() + AppConfig.FILE_EXTENSION);

        appConfig.ensureRecordsDirectoryForRead();

        if (!Files.exists(filePath)) {
            throw new RecordNotFoundException(String.format(ErrorMessage.PLAYER_RECORD_NOT_FOUND, filePath));
        }

        List<UUID> gameIds = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String value = line.trim();
                if (value.isEmpty()) {
                    continue;
                }
                gameIds.add(UUID.fromString(value));
            }
        } catch (IllegalArgumentException e) {
            throw new RecordReadException(String.format(ErrorMessage.INVALID_PLAYER_RECORD), e);
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.PLAYER_RECORD_READ_FAILED, filePath), e);
        }
        return gameIds;
    }

    @Override
    public boolean savePlayerGame(UUID playerId, UUID gameId) {
        Path filePath = appConfig.getRecordsPath()
                .resolve(playerId.toString() + AppConfig.FILE_EXTENSION);

        List<UUID> existingGames;
        try {
            existingGames = getPlayerGames(playerId);
        } catch (RecordNotFoundException e) {
            existingGames = Collections.emptyList();
        }

        if (existingGames.contains(gameId)) {
            return true;
        }

        appConfig.ensureRecordsDirectoryForWrite();
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                writer.write(gameId.toString());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            throw new RecordWriteException(String.format(ErrorMessage.PLAYER_RECORD_WRITE_FAILED, filePath), e);
        }
    }

    private Player toPlayer(Path file, Map<UUID, String> names) {
        String fileName = file.getFileName().toString();
        if (!fileName.endsWith(AppConfig.FILE_EXTENSION)) {
            return null;
        }

        UUID playerId;
        try {
            playerId = UUID.fromString(fileName.substring(0, fileName.length() - AppConfig.FILE_EXTENSION.length()));
        } catch (IllegalArgumentException e) {
            return null;
        }

        List<UUID> gameIds = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String value = line.trim();
                if (value.isEmpty()) {
                    continue;
                }
                if (value.contains(",")) {
                    return null;
                }
                try {
                    gameIds.add(UUID.fromString(value));
                } catch (IllegalArgumentException e) {
                    return null;
                }
            }
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.PLAYER_RECORD_READ_FAILED, file), e);
        }
        if (gameIds.isEmpty()) {
            return null;
        }
        String name = names.get(playerId);
        return new Player(playerId, name != null ? name : findNameInHistory(playerId, gameIds));
    }

    private String findNameInHistory(UUID playerId, List<UUID> gameIds) {
        for (int i = gameIds.size() - 1; i >= 0; i--) {
            Path game = appConfig.getRecordsPath().resolve(gameIds.get(i) + AppConfig.FILE_EXTENSION);
            if (Files.notExists(game)) {
                continue;
            }
            try (BufferedReader reader = Files.newBufferedReader(game)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] fields = line.split(",", -1);
                    if (fields.length == 6 && playerId.toString().equalsIgnoreCase(fields[1].trim())
                            && !fields[2].trim().isEmpty()) {
                        return fields[2].trim();
                    }
                }
            } catch (IOException e) {
                throw new RecordReadException(String.format(ErrorMessage.GAME_RECORD_READ_FAILED, game), e);
            }
        }
        return null;
    }
}
