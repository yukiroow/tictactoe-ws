package com.svi.service.impl;

import com.svi.constant.ErrorMessage;
import com.svi.dto.response.GameResponse;
import com.svi.dto.response.MoveResponse;
import com.svi.dto.response.PlayerGameResponse;
import com.svi.dto.response.PlayerGamesResponse;
import com.svi.dto.response.SaveMoveResponse;
import com.svi.model.Game;
import com.svi.model.Move;
import com.svi.model.Player;
import com.svi.repository.GameRepository;
import com.svi.repository.PlayerRepository;
import com.svi.service.GameService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class GameServiceImpl implements GameService {
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String RECORDS_FOUND = "Records found.";
    private static final String RECORD_SAVED = "Record saved.";

    @Inject
    private GameRepository gameRepository;

    @Inject
    private PlayerRepository playerRepository;

    @Override
    public GameResponse getGame(UUID gameId) {
        Game game = gameRepository.getGame(gameId);
        List<MoveResponse> moves = new ArrayList<>();
        for (Move move : game.getMoves()) {
            moves.add(new MoveResponse(
                    game.getGameId().toString(),
                    move.getPlayer().getPlayerId().toString(),
                    move.getSymbol().name(),
                    move.getMoveLocation(),
                    move.getDateSave().format(DATE_FORMATTER)));
        }
        return new GameResponse(moves, RECORDS_FOUND);
    }

    @Override
    public PlayerGamesResponse getPlayerGames(UUID playerId) {
        List<PlayerGameResponse> games = new ArrayList<>();
        for (UUID gameId : playerRepository.getPlayerGames(playerId)) {
            games.add(new PlayerGameResponse(gameId.toString()));
        }
        return new PlayerGamesResponse(games, RECORDS_FOUND);
    }

    @Override
    public SaveMoveResponse saveMove(UUID gameId, Player player, Move move) {
        boolean gameSaved = gameRepository.saveGameMove(gameId, player, move);
        boolean playerSaved = playerRepository.savePlayerGame(player.getPlayerId(), gameId);
        return new SaveMoveResponse(gameSaved && playerSaved
                ? RECORD_SAVED
                : ErrorMessage.RECORD_COULD_NOT_BE_SAVED);
    }
}
