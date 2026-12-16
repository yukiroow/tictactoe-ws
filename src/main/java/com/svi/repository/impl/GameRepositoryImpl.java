package com.svi.repository.impl;

import com.svi.config.AppConfig;
import com.svi.constant.DateTimeFormat;
import com.svi.constant.ErrorMessage;
import com.svi.enums.MoveSymbol;
import com.svi.exceptions.RecordNotFoundException;
import com.svi.exceptions.RecordReadException;
import com.svi.exceptions.RecordWriteException;
import com.svi.model.Game;
import com.svi.model.Move;
import com.svi.model.Player;
import com.svi.repository.GameRepository;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@ApplicationScoped
public class GameRepositoryImpl implements GameRepository {
    private final AppConfig appConfig;

    public GameRepositoryImpl() {
        this.appConfig = null;
    }

    @Inject
    public GameRepositoryImpl(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    @Override
    public Game getGame(UUID gameId) {
        Path filePath = Objects.requireNonNull(appConfig).getRecordsPath()
                .resolve(gameId.toString() + AppConfig.FILE_EXTENSION);

        try {
            appConfig.ensureRecordsDirectory();
        } catch (IOException e) {
            throw new RecordReadException(String.format(ErrorMessage.RECORDS_DIRECTORY_CREATE_FAILED,
                    appConfig.getRecordsPath()), e);
        }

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
        Path filePath = Objects.requireNonNull(appConfig).getRecordsPath()
                .resolve(gameId.toString() + AppConfig.FILE_EXTENSION);
        String record = String.join(",", gameId.toString(), player.getPlayerId().toString(),
                player.getPlayerName(), gameMove.getSymbol().toString(),
                String.valueOf(gameMove.getMoveLocation()),
                gameMove.getDateSave().format(DateTimeFormat.RECORD_FORMATTER));

        try {
            appConfig.ensureRecordsDirectory();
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
