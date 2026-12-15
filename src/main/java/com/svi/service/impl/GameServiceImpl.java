package com.svi.service.impl;

import com.svi.constant.DateTimeFormat;
import com.svi.constant.ErrorMessage;
import com.svi.constant.SuccessMessage;
import com.svi.dto.item.MoveItem;
import com.svi.dto.item.PlayerGameItem;
import com.svi.dto.response.GameResponse;
import com.svi.dto.response.PlayerGamesResponse;
import com.svi.dto.response.SaveMoveResponse;
import com.svi.model.Game;
import com.svi.model.Move;
import com.svi.model.Player;
import com.svi.repository.GameRepository;
import com.svi.repository.PlayerRepository;
import com.svi.service.GameService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Singleton;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;

    public GameServiceImpl() {
        this.gameRepository = null;
        this.playerRepository = null;
    }

    @Inject
    public GameServiceImpl(GameRepository gameRepository, PlayerRepository playerRepository) {
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
    }

    @Override
    public GameResponse getGame(UUID gameId) {
        Game game = gameRepository.getGame(gameId);
        List<MoveItem> moves = new ArrayList<>();
        for (Move move : game.getMoves()) {
            moves.add(new MoveItem(
                    game.getGameId().toString(),
                    move.getPlayer().getPlayerId().toString(),
                    move.getSymbol().name(),
                    move.getMoveLocation(),
                    move.getDateSave().format(DateTimeFormat.RECORD_FORMATTER)));
        }
        return new GameResponse(moves, SuccessMessage.RECORDS_FOUND);
    }

    @Override
    public PlayerGamesResponse getPlayerGames(UUID playerId) {
        List<PlayerGameItem> games = new ArrayList<>();
        for (UUID gameId : playerRepository.getPlayerGames(playerId)) {
            games.add(new PlayerGameItem(gameId.toString()));
        }
        return new PlayerGamesResponse(games, SuccessMessage.RECORDS_FOUND);
    }

    @Override
    public SaveMoveResponse saveMove(UUID gameId, Player player, Move move) {
        boolean gameSaved = gameRepository.saveGameMove(gameId, player, move);
        boolean playerSaved = playerRepository.savePlayerGame(player.getPlayerId(), gameId);
        return new SaveMoveResponse(gameSaved && playerSaved
                ? SuccessMessage.RECORD_SAVED
                : ErrorMessage.RECORD_COULD_NOT_BE_SAVED);
    }
}
