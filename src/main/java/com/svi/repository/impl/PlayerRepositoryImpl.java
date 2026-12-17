package com.svi.repository.impl;

import com.svi.config.AppConfig;
import com.svi.config.RecordConfig;
import com.svi.config.StorageInitializer;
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
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

@ApplicationScoped
public class PlayerRepositoryImpl implements PlayerRepository {
    private final AppConfig appConfig;
    private final StorageInitializer storageInitializer;

    @Inject
    public PlayerRepositoryImpl(AppConfig appConfig, StorageInitializer storageInitializer) {
        this.appConfig = appConfig;
        this.storageInitializer = storageInitializer;
    }

    @Override
    public synchronized Player findOrCreatePlayer(String playerName) {
        Path filePath = storageInitializer.ensurePlayersFile();
        for (Map.Entry<UUID, String> entry : readPlayerNames(filePath).entrySet()) {
            if (entry.getValue().equals(playerName)) {
                return new Player(entry.getKey(), playerName);
            }
        }

        UUID playerId = UUID.randomUUID();
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.APPEND)) {
            writer.write(playerId + "," + playerName);
            writer.newLine();
        } catch (IOException e) {
            throw new RecordWriteException(String.format(ErrorMessage.PLAYER_RECORD_WRITE_FAILED, filePath), e);
        }
        return new Player(playerId, playerName);
    }

    private synchronized Map<UUID, String> readPlayerNames(Path filePath) {
        Map<UUID, String> names = new LinkedHashMap<>();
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
        Map<UUID, String> names = readPlayerNames(storageInitializer.ensurePlayersFile());

        storageInitializer.ensureRecordsDirectoryForRead();

        try (Stream<Path> files = Files.list(appConfig.getRecordConfig().getRecordsPath())) {
            files.forEach(file -> {
                Player player = toPlayer(file, names);
                if (player != null) {
                    players.add(player);
                }
            });
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.RECORDS_DIRECTORY_READ_FAILED,
                    appConfig.getRecordConfig().getRecordsPath()), e);
        }
        players.sort(Comparator.comparing(player -> player.getPlayerId().toString()));
        return players;
    }

    @Override
    public List<UUID> getPlayerGames(UUID playerId) {
        Path filePath = appConfig.getRecordConfig().getRecordPath(playerId);

        storageInitializer.ensureRecordsDirectoryForRead();

        if (!Files.exists(filePath)) {
            throw new RecordNotFoundException(String.format(ErrorMessage.PLAYER_RECORD_NOT_FOUND, filePath));
        }

        return readGameIds(filePath).orElseThrow(() -> new RecordReadException(ErrorMessage.INVALID_PLAYER_RECORD));
    }

    private Optional<List<UUID>> readGameIds(Path filePath) {
        List<UUID> gameIds = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String value = line.trim();
                if (value.isEmpty()) {
                    continue;
                }
                if (value.contains(",")) {
                    return Optional.empty();
                }
                gameIds.add(UUID.fromString(value));
            }
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.PLAYER_RECORD_READ_FAILED, filePath), e);
        }
        return Optional.of(gameIds);
    }

    @Override
    public boolean savePlayerGame(UUID playerId, UUID gameId) {
        Path filePath = appConfig.getRecordConfig().getRecordPath(playerId);

        List<UUID> existingGames;
        try {
            existingGames = getPlayerGames(playerId);
        } catch (RecordNotFoundException e) {
            existingGames = Collections.emptyList();
        }

        if (existingGames.contains(gameId)) {
            return true;
        }

        storageInitializer.ensureRecordsDirectoryForWrite();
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
        if (!fileName.endsWith(RecordConfig.FILE_EXTENSION) || !Files.isRegularFile(file)) {
            return null;
        }

        UUID playerId;
        try {
            playerId = UUID.fromString(fileName.substring(0, fileName.length() - RecordConfig.FILE_EXTENSION.length()));
        } catch (IllegalArgumentException e) {
            return null;
        }
        List<UUID> gameIds = readGameIds(file).orElse(Collections.emptyList());
        if (gameIds.isEmpty()) {
            return null;
        }
        String name = names.get(playerId);
        return new Player(playerId, name != null ? name : findNameInHistory(playerId, gameIds));
    }

    private String findNameInHistory(UUID playerId, List<UUID> gameIds) {
        for (int i = gameIds.size() - 1; i >= 0; i--) {
            Path game = appConfig.getRecordConfig().getRecordPath(gameIds.get(i));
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
