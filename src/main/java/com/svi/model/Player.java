package com.svi.model;

import java.util.List;
import java.util.UUID;

public class Player {
    private UUID playerId;
    private List<Game> games;

    public Player(UUID playerId, List<Game> games) {
        this.playerId = playerId;
        this.games = games;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public void setPlayerId(UUID playerId) {
        this.playerId = playerId;
    }

    public List<Game> getGames() {
        return games;
    }

    public void setGames(List<Game> games) {
        this.games = games;
    }
}
