package com.svi.service.impl;

import com.svi.dto.response.GameResponse;
import com.svi.dto.response.PlayerGamesResponse;
import com.svi.model.Move;
import com.svi.model.Player;
import com.svi.repository.GameRepository;
import com.svi.repository.PlayerRepository;
import com.svi.service.GameService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.UUID;

@ApplicationScoped
public class GameServiceImpl implements GameService {
    @Inject
    private GameRepository gameRepository;

    @Inject
    private PlayerRepository playerRepository;

    @Override
    public GameResponse getGame(UUID gameId) {
        return null;
    }

    @Override
    public PlayerGamesResponse getPlayerGames(UUID playerId) {
        return null;
    }

    @Override
    public boolean saveMove(UUID gameId, Player player, Move move) {
        boolean gameSaved = gameRepository.saveGameMove(gameId, player, move);
        boolean playerSaved = playerRepository.savePlayerGame(player.getPlayerId(), gameId);
        return gameSaved && playerSaved;
    }
}
