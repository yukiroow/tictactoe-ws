package com.svi.repository.impl;

import com.svi.config.AppConfig;
import com.svi.config.RecordConfig;
import com.svi.config.StorageInitializer;
import com.svi.constant.DateTimeFormat;
import com.svi.constant.ErrorMessage;
import com.svi.enums.MoveSymbol;
import com.svi.exceptions.RecordNotFoundException;
import com.svi.exceptions.RecordReadException;
import com.svi.exceptions.RecordWriteException;
import com.svi.model.Game;
import com.svi.model.Lobby;
import com.svi.model.Move;
import com.svi.model.Player;
import com.svi.repository.GameRepository;
import com.svi.util.UuidUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

@ApplicationScoped
public class GameRepositoryImpl implements GameRepository {
    private final AppConfig appConfig;
    private final StorageInitializer storageInitializer;

    @Inject
    public GameRepositoryImpl(AppConfig appConfig, StorageInitializer storageInitializer) {
        this.appConfig = appConfig;
        this.storageInitializer = storageInitializer;
    }

    @Override
    public synchronized UUID createLobby(String lobbyCode, UUID creatorId) {
        Path file = storageInitializer.ensureLobbiesFile();
        UUID gameId = UUID.randomUUID();
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardOpenOption.APPEND)) {
            writer.write(String.join(",", lobbyCode, gameId.toString(), Instant.now().toString(), creatorId.toString()));
            writer.newLine();
        } catch (IOException e) {
            throw new RecordWriteException(String.format(ErrorMessage.LOBBY_WRITE_FAILED, file), e);
        }
        return gameId;
    }

    @Override
    public synchronized Lobby findLatestLobby(String lobbyCode) {
        Path file = storageInitializer.ensureLobbiesFile();
        Instant latest = null;
        Lobby lobby = null;
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",", -1);
                if (!fields[0].equals(lobbyCode)) {
                    continue;
                }
                if (fields.length != 3 && fields.length != 4) {
                    throw new RecordReadException(ErrorMessage.INVALID_LOBBY_RECORD);
                }
                Instant created = Instant.parse(fields[2]);
                if (latest == null || !created.isBefore(latest)) {
                    lobby = new Lobby(parseLobbyId(fields[1]), fields.length == 4 ? parseLobbyId(fields[3]) : null);
                    latest = created;
                }
            }
        } catch (DateTimeParseException e) {
            throw new RecordReadException(ErrorMessage.INVALID_LOBBY_RECORD, e);
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.LOBBY_READ_FAILED, file), e);
        }
        if (lobby == null) {
            throw new RecordNotFoundException(String.format(ErrorMessage.LOBBY_NOT_FOUND, lobbyCode));
        }
        return lobby;
    }

    private UUID parseLobbyId(String value) {
        return UuidUtil.parse(value).orElseThrow(() -> new RecordReadException(ErrorMessage.INVALID_LOBBY_RECORD));
    }

    @Override
    public List<UUID> getGameIds() {
        storageInitializer.ensureRecordsDirectoryForRead();
        Path directory = appConfig.getRecordConfig().getRecordsPath();
        Set<UUID> ids = new TreeSet<>(Comparator.comparing(UUID::toString));
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "*" + RecordConfig.FILE_EXTENSION)) {
            for (Path file : files) {
                String name = file.getFileName().toString();
                String id = name.substring(0, name.length() - RecordConfig.FILE_EXTENSION.length());
                UuidUtil.parse(id).filter(gameId -> hasSavedMove(file, gameId)).ifPresent(ids::add);
            }
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.RECORDS_DIRECTORY_READ_FAILED, directory), e);
        }
        return new ArrayList<>(ids);
    }

    private boolean hasSavedMove(Path file, UUID gameId) {
        if (!Files.isRegularFile(file)) {
            return false;
        }
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String firstMove = reader.readLine();
            if (firstMove == null || !firstMove.contains(",")) {
                return false;
            }
            parseRawMove(gameId, firstMove);
            return true;
        } catch (RecordReadException e) {
            return false;
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.GAME_RECORD_READ_FAILED, file), e);
        }
    }

    @Override
    public Game getGame(UUID gameId) {
        Path filePath = appConfig.getRecordConfig().getRecordPath(gameId);

        storageInitializer.ensureRecordsDirectoryForRead();

        if (!Files.exists(filePath)) {
            throw new RecordNotFoundException(String.format(ErrorMessage.GAME_RECORD_NOT_FOUND, filePath));
        }

        List<Move> moves = new ArrayList<>();

        try (BufferedReader fileReader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = fileReader.readLine()) != null) {
                moves.add(parseRawMove(gameId, line));
            }
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.GAME_RECORD_READ_FAILED, filePath), e);
        }

        return new Game(gameId, moves);
    }

    @Override
    public boolean saveGameMove(UUID gameId, Player player, Move gameMove) {
        Path filePath = appConfig.getRecordConfig().getRecordPath(gameId);
        String record = String.join(",",
                gameId.toString(),
                player.getPlayerId().toString(),
                player.getPlayerName(),
                gameMove.getSymbol().toString(),
                String.valueOf(gameMove.getMoveLocation()),
                gameMove.getDateSave().format(DateTimeFormat.RECORD_FORMATTER)
        );

        storageInitializer.ensureRecordsDirectoryForWrite();
        try {
            if (Files.notExists(filePath)) {
                Files.createFile(filePath);
            }

            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.APPEND)) {
                writer.write(record);
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            throw new RecordWriteException(String.format(ErrorMessage.GAME_RECORD_WRITE_FAILED, filePath), e);
        }
    }

    private Move parseRawMove(UUID gameId, String rawGame) {
        String[] fields = rawGame.split(",", -1);
        if (fields.length != 6) {
            throw new RecordReadException(String.format(ErrorMessage.INVALID_FIELD_COUNT, fields.length));
        }

        try {
            UUID lineGameId = UUID.fromString(fields[0].trim());
            if (!lineGameId.equals(gameId)) {
                throw new RecordReadException(String.format(ErrorMessage.GAME_ID_MISMATCH, fields[0].trim()));
            }

            UUID playerId = UUID.fromString(fields[1].trim());
            String playerName = fields[2].trim();
            MoveSymbol symbol = MoveSymbol.valueOf(fields[3].trim());
            int location = Integer.parseInt(fields[4].trim());
            LocalDateTime dateSave = LocalDateTime.parse(fields[5].trim(), DateTimeFormat.RECORD_FORMATTER);

            return new Move(new Player(playerId, playerName), symbol, location, dateSave);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new RecordReadException(String.format(ErrorMessage.INVALID_MOVE_RECORD, rawGame), e);
        }
    }
}
