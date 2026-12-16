package com.svi.service.impl;

import com.svi.constant.ErrorMessage;
import com.svi.constant.SuccessMessage;
import com.svi.dto.response.GameResponse;
import com.svi.dto.response.PlayerGamesResponse;
import com.svi.dto.response.SaveMoveResponse;
import com.svi.mapper.item.MoveItemMapper;
import com.svi.mapper.item.PlayerGameItemMapper;
import com.svi.model.Game;
import com.svi.model.Move;
import com.svi.model.Player;
import com.svi.repository.GameRepository;
import com.svi.repository.PlayerRepository;
import com.svi.service.GameService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Objects;
import java.util.UUID;

@ApplicationScoped
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final MoveItemMapper moveItemMapper;
    private final PlayerGameItemMapper playerGameItemMapper;

    public GameServiceImpl() {
        this.gameRepository = null;
        this.playerRepository = null;
        this.moveItemMapper = null;
        this.playerGameItemMapper = null;
    }

    @Inject
    public GameServiceImpl(GameRepository gameRepository, PlayerRepository playerRepository,
                           MoveItemMapper moveItemMapper, PlayerGameItemMapper playerGameItemMapper) {
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.moveItemMapper = moveItemMapper;
        this.playerGameItemMapper = playerGameItemMapper;
    }

    @Override
    public GameResponse getGame(UUID gameId) {
        Game game = Objects.requireNonNull(gameRepository).getGame(gameId);
        return new GameResponse(Objects.requireNonNull(moveItemMapper).toMoveItems(game),
                SuccessMessage.RECORDS_FOUND);
    }

    @Override
    public PlayerGamesResponse getPlayerGames(UUID playerId) {
        return new PlayerGamesResponse(
                Objects.requireNonNull(playerGameItemMapper)
                        .toPlayerGameItems(Objects.requireNonNull(playerRepository)
                                .getPlayerGames(playerId)),
                SuccessMessage.RECORDS_FOUND);
    }

    @Override
    public SaveMoveResponse saveMove(UUID gameId, Player player, Move move) {
        boolean gameSaved = Objects.requireNonNull(gameRepository)
                .saveGameMove(gameId, player, move);
        boolean playerSaved = Objects.requireNonNull(playerRepository)
                .savePlayerGame(player.getPlayerId(), gameId);
        return new SaveMoveResponse(gameSaved && playerSaved
                ? SuccessMessage.RECORD_SAVED
                : ErrorMessage.RECORD_COULD_NOT_BE_SAVED);
    }
}
