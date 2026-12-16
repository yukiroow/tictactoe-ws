package com.svi.model;

import java.util.UUID;

public class Player {
    private UUID playerId;
    private String playerName;

    public Player(UUID playerId) {
        this(playerId, null);
    }

    public Player(UUID playerId, String playerName) {
        this.playerId = playerId;
        this.playerName = playerName;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public void setPlayerId(UUID playerId) {
        this.playerId = playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
}
