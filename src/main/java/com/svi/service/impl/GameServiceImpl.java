package com.svi.service.impl;

import com.svi.constant.ErrorMessage;
import com.svi.constant.SuccessMessage;
import com.svi.dto.item.GameItem;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.GameResponse;
import com.svi.dto.response.GamesResponse;
import com.svi.dto.response.SaveMoveResponse;
import com.svi.exceptions.InvalidPlayerException;
import com.svi.exceptions.InvalidPositionException;
import com.svi.exceptions.InvalidSymbolException;
import com.svi.exceptions.InvalidUuidException;
import com.svi.exceptions.RecordNotFoundException;
import com.svi.mapper.item.GameItemMapper;
import com.svi.mapper.item.MoveItemMapper;
import com.svi.mapper.request.SaveMoveRequestMapper;
import com.svi.model.Game;
import com.svi.model.Lobby;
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
    private final GameItemMapper gameItemMapper;
    private final SaveMoveRequestMapper saveMoveRequestMapper;

    @Inject
    public GameServiceImpl(GameRepository gameRepository, PlayerRepository playerRepository,
                           MoveItemMapper moveItemMapper, SaveMoveRequestMapper saveMoveRequestMapper,
                           GameItemMapper gameItemMapper) {
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.moveItemMapper = moveItemMapper;
        this.gameItemMapper = gameItemMapper;
        this.saveMoveRequestMapper = saveMoveRequestMapper;
    }

    @Override
    public GameItem createLobby(String lobbyCode, String creatorId) {
        UUID playerId = parsePlayerId(creatorId);
        return gameItemMapper.toGameItem(gameRepository.createLobby(lobbyCode.trim(), playerId));
    }

    @Override
    public GameItem resolveLobby(String lobbyCode, String joinerId) {
        UUID playerId = parsePlayerId(joinerId);
        Lobby lobby = gameRepository.findLatestLobby(lobbyCode.trim());
        if (playerId.equals(lobby.getCreatorId())) {
            throw new InvalidPlayerException(ErrorMessage.CREATOR_CANNOT_JOIN);
        }
        return gameItemMapper.toGameItem(lobby.getGameId());
    }

    private UUID parsePlayerId(String value) {
        return UuidUtil.parse(value).orElseThrow(() -> new InvalidPlayerException(ErrorMessage.INVALID_PLAYER_ID));
    }

    @Override
    public GamesResponse getGames(int page, int limit) {
        List<UUID> gameIds = gameRepository.getGameIds();
        return new GamesResponse(
                gameItemMapper.toGameItems(Pagination.page(gameIds, page, limit)),
                SuccessMessage.RECORDS_FOUND,
                page,
                gameIds.size());
    }

    @Override
    public GameResponse getGame(String gameId, int page, int limit) {
        UUID id = UuidUtil.parse(gameId).orElseThrow(InvalidUuidException::new);
        Game game = gameRepository.getGame(id);
        List<Move> moves = game.getMoves();
        return new GameResponse(
                moveItemMapper.toMoveItems(game.getGameId(), Pagination.page(moves, page, limit)),
                SuccessMessage.RECORDS_FOUND,
                page,
                moves.size());
    }

    @Override
    public synchronized SaveMoveResponse saveMove(SaveMoveRequest request) {
        UUID gameId = saveMoveRequestMapper.toGameId(request);
        Player player = saveMoveRequestMapper.toPlayer(request);
        Move move = saveMoveRequestMapper.toMove(request, player);

        validateMove(gameId, move);

        boolean gameSaved = gameRepository.saveGameMove(gameId, player, move);
        boolean playerSaved = playerRepository.savePlayerGame(player.getPlayerId(), gameId);
        return new SaveMoveResponse(gameSaved && playerSaved ? SuccessMessage.RECORD_SAVED : ErrorMessage.RECORD_COULD_NOT_BE_SAVED);
    }

    private void validateMove(UUID gameId, Move move) {
        UUID playerId = move.getPlayer().getPlayerId();
        if (gameId.equals(playerId)) {
            throw new InvalidPlayerException(ErrorMessage.GAME_PLAYER_ID_CONFLICT);
        }
        Game game;
        try {
            game = gameRepository.getGame(gameId);
        } catch (RecordNotFoundException e) {
            return;
        }
        for (Move current : game.getMoves()) {
            if (current.getMoveLocation() == move.getMoveLocation()) {
                throw new InvalidPositionException(ErrorMessage.POSITION_ALREADY_TAKEN);
            }
            boolean samePlayer = current.getPlayer().getPlayerId().equals(playerId);
            boolean sameSymbol = current.getSymbol() == move.getSymbol();
            if (samePlayer != sameSymbol) {
                throw new InvalidSymbolException(samePlayer ? ErrorMessage.SYMBOL_CHANGE : ErrorMessage.SYMBOL_TAKEN);
            }
        }
    }
}
