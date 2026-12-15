package com.svi.dto.response;

public class PlayerResponse {
    private String playerId;

    public PlayerResponse() {
    }

    public PlayerResponse(String playerId) {
        this.playerId = playerId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }
}
