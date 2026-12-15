package com.svi.model;

import java.util.UUID;

public class Player {
    private UUID playerId;

    public Player(UUID playerId) {
        this.playerId = playerId;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public void setPlayerId(UUID playerId) {
        this.playerId = playerId;
    }
}
