package com.svi.repository.impl;

import com.svi.model.Player;
import com.svi.repository.PlayerRepository;

import java.util.List;
import java.util.UUID;

public class PlayerRepositoryImpl implements PlayerRepository {
    @Override
    public List<Player> getPlayers() {
        return null;
    }

    @Override
    public List<UUID> getPlayerGames(UUID playerId) {
        return null;
    }
}
