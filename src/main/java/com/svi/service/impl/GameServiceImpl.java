package com.svi.service.impl;

import com.svi.constant.ErrorMessage;
import com.svi.constant.SuccessMessage;
import com.svi.dto.response.GameResponse;
import com.svi.dto.response.SaveMoveResponse;
import com.svi.dto.item.MoveItem;
import com.svi.mapper.item.MoveItemMapper;
import com.svi.model.Game;
import com.svi.model.Move;
import com.svi.model.Player;
import com.svi.repository.GameRepository;
import com.svi.repository.PlayerRepository;
import com.svi.service.GameService;
import com.svi.util.Pagination;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final MoveItemMapper moveItemMapper;

    @Inject
    public GameServiceImpl(GameRepository gameRepository, PlayerRepository playerRepository,
                           MoveItemMapper moveItemMapper) {
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.moveItemMapper = moveItemMapper;
    }

    @Override
    public GameResponse getGame(UUID gameId, int page, int limit) {
        Game game = gameRepository.getGame(gameId);
        List<MoveItem> moves = moveItemMapper.toMoveItems(game);
        return new GameResponse(
                Pagination.page(moves, page, limit),
                SuccessMessage.RECORDS_FOUND,
                page,
                moves.size());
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
