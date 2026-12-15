package com.svi.dto.item;

public class PlayerItem {
    private String playerId;

    public PlayerItem() {
    }

    public PlayerItem(String playerId) {
        this.playerId = playerId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }
}
