package com.svi.service.impl;

import com.svi.dto.response.GameResponse;
import com.svi.dto.response.PlayerGamesResponse;
import com.svi.model.Game;
import com.svi.service.GameService;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class GameServiceImpl implements GameService {
    @Override
    public GameResponse getGame(UUID gameId) {
        return null;
    }

    @Override
    public PlayerGamesResponse getPlayerGames(UUID playerId) {
        return null;
    }
}
