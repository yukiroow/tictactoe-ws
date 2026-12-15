package com.svi.repository.impl;

import com.svi.constant.ErrorMessage;
import com.svi.exceptions.RecordNotFoundException;
import com.svi.exceptions.RecordReadException;
import com.svi.exceptions.RecordWriteException;
import com.svi.model.Player;
import com.svi.repository.PlayerRepository;

import javax.enterprise.context.ApplicationScoped;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class PlayerRepositoryImpl implements PlayerRepository {
    private static final Path RECORDS_PATH = Paths.get("records");

    @Override
    public List<Player> getPlayers() {
        return null;
    }

    @Override
    public List<UUID> getPlayerGames(UUID playerId) {
        Path filePath = RECORDS_PATH.resolve(playerId.toString() + ".txt");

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
        Path filePath = RECORDS_PATH.resolve(playerId.toString() + ".txt");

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
            Files.createDirectories(RECORDS_PATH);
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                writer.write(gameId.toString());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            throw new RecordWriteException(String.format(ErrorMessage.PLAYER_RECORD_WRITE_FAILED, filePath), e);
        }
    }
}
