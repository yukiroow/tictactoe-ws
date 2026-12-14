package com.svi.repository.impl;

import com.svi.model.Game;
import com.svi.repository.GameRepository;

import java.util.List;
import java.util.UUID;

public class GameRepositoryImpl implements GameRepository {
    @Override
    public Game getGame(UUID gameId) {
        return null;
    }

    @Override
    public List<Game> getPlayerGames(UUID playerId) {
        return null;
    }
}
