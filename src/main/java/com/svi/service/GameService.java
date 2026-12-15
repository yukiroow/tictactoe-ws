package com.svi.service;

import com.svi.dto.response.GameResponse;
import com.svi.dto.response.PlayerGamesResponse;
import com.svi.model.Move;
import com.svi.model.Player;

import java.util.UUID;

public interface GameService {
    GameResponse getGame(UUID gameId);

    PlayerGamesResponse getPlayerGames(UUID playerId);

    boolean saveMove(UUID gameId, Player player, Move move);
}
