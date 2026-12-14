package com.svi.service;

import com.svi.dto.response.GameResponse;
import com.svi.dto.response.PlayerGamesResponse;
import com.svi.model.Game;

import java.util.List;
import java.util.UUID;

public interface GameService {
    GameResponse getGame(UUID gameId);

    PlayerGamesResponse getPlayerGames(UUID playerId);
}
