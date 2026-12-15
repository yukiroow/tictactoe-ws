package com.svi.repository;

import com.svi.model.Player;

import java.util.List;
import java.util.UUID;

public interface PlayerRepository {
    List<Player> getPlayers();

    List<UUID> getPlayerGames(UUID playerId);

    boolean savePlayerGame(UUID playerId, UUID gameId);
}
