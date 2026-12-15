package com.svi.dto.response;

public class PlayerGameResponse {
    private String gameId;

    public PlayerGameResponse() {
    }

    public PlayerGameResponse(String gameId) {
        this.gameId = gameId;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }
}
