package com.svi.service.impl;

import com.svi.constant.ErrorMessage;
import com.svi.constant.SuccessMessage;
import com.svi.dto.item.MoveItem;
import com.svi.dto.item.PlayerGameItem;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.GameResponse;
import com.svi.dto.response.SaveMoveResponse;
import com.svi.exceptions.InvalidPositionException;
import com.svi.exceptions.RecordNotFoundException;
import com.svi.exceptions.InvalidUuidException;
import com.svi.mapper.item.MoveItemMapper;
import com.svi.mapper.item.PlayerGameItemMapper;
import com.svi.mapper.request.SaveMoveRequestMapper;
import com.svi.model.Game;
import com.svi.model.Move;
import com.svi.model.Player;
import com.svi.repository.GameRepository;
import com.svi.repository.PlayerRepository;
import com.svi.service.GameService;
import com.svi.util.Pagination;
import com.svi.util.UuidUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final MoveItemMapper moveItemMapper;
    private final PlayerGameItemMapper playerGameItemMapper;
    private final SaveMoveRequestMapper saveMoveRequestMapper;

    @Inject
    public GameServiceImpl(GameRepository gameRepository, PlayerRepository playerRepository,
                           MoveItemMapper moveItemMapper, SaveMoveRequestMapper saveMoveRequestMapper,
                           PlayerGameItemMapper playerGameItemMapper) {
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.moveItemMapper = moveItemMapper;
        this.playerGameItemMapper = playerGameItemMapper;
        this.saveMoveRequestMapper = saveMoveRequestMapper;
    }

    @Override
    public PlayerGameItem createLobby(String lobbyCode) {
        return playerGameItemMapper.toPlayerGameItem(gameRepository.createLobby(lobbyCode.trim()));
    }

    @Override
    public PlayerGameItem resolveLobby(String lobbyCode) {
        return playerGameItemMapper.toPlayerGameItem(gameRepository.findLatestGameId(lobbyCode.trim()));
    }

    @Override
    public GameResponse getGame(String gameId, int page, int limit) {
        UUID id = UuidUtil.parse(gameId).orElseThrow(InvalidUuidException::new);
        Game game = gameRepository.getGame(id);
        List<MoveItem> moves = moveItemMapper.toMoveItems(game);
        return new GameResponse(Pagination.page(moves, page, limit), SuccessMessage.RECORDS_FOUND, page, moves.size());
    }

    @Override
    public synchronized SaveMoveResponse saveMove(SaveMoveRequest request) {
        UUID gameId = saveMoveRequestMapper.toGameId(request);
        Player player = saveMoveRequestMapper.toPlayer(request);
        Move move = saveMoveRequestMapper.toMove(request, player);

        if (!validateMove(gameId, move)) {
            throw new InvalidPositionException(ErrorMessage.POSITION_ALREADY_TAKEN);
        }

        boolean gameSaved = gameRepository.saveGameMove(gameId, player, move);
        boolean playerSaved = playerRepository.savePlayerGame(player.getPlayerId(), gameId);
        return new SaveMoveResponse(gameSaved && playerSaved ? SuccessMessage.RECORD_SAVED : ErrorMessage.RECORD_COULD_NOT_BE_SAVED);
    }

    private boolean validateMove(UUID gameId, Move move) {
        try {
            Game game = gameRepository.getGame(gameId);
            return game.getMoves().stream()
                    .noneMatch(current -> current.getMoveLocation() == move.getMoveLocation());
        } catch (RecordNotFoundException e) {
            return true;
        }
    }
}
