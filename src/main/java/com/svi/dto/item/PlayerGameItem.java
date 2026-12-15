package com.svi.dto.item;

public class PlayerGameItem {
    private String gameId;

    public PlayerGameItem() {
    }

    public PlayerGameItem(String gameId) {
        this.gameId = gameId;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }
}
