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
import java.util.*;
import java.util.stream.Stream;

@ApplicationScoped
public class PlayerRepositoryImpl implements PlayerRepository {
    private final AppConfig appConfig;

    public PlayerRepositoryImpl() {
        this.appConfig = null;
    }

    @Inject
    public PlayerRepositoryImpl(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    @Override
    public List<Player> getPlayers() {
        List<Player> players = new ArrayList<>();

        try {
            Objects.requireNonNull(appConfig).ensureRecordsDirectory();
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.RECORDS_DIRECTORY_CREATE_FAILED,
                    Objects.requireNonNull(appConfig).getRecordsPath()), e);
        }

        try (Stream<Path> files = Files.list(appConfig.getRecordsPath())) {
            files.forEach(file -> {
                Player player = toPlayer(file);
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
        Path filePath = Objects.requireNonNull(appConfig).getRecordsPath()
                .resolve(playerId.toString() + AppConfig.FILE_EXTENSION);

        try {
            appConfig.ensureRecordsDirectory();
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.RECORDS_DIRECTORY_CREATE_FAILED,
                    appConfig.getRecordsPath()), e);
        }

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
        Path filePath = Objects.requireNonNull(appConfig).getRecordsPath()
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

        try {
            appConfig.ensureRecordsDirectory();
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                writer.write(gameId.toString());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            throw new RecordWriteException(String.format(ErrorMessage.PLAYER_RECORD_WRITE_FAILED, filePath), e);
        }
    }

    private Player toPlayer(Path file) {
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

        boolean hasGame = false;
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
                    UUID.fromString(value);
                } catch (IllegalArgumentException e) {
                    return null;
                }
                hasGame = true;
            }
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.PLAYER_RECORD_READ_FAILED, file), e);
        }
        return hasGame ? new Player(playerId) : null;
    }
}
