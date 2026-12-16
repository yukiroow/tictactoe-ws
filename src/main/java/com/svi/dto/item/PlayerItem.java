package com.svi.dto.item;

import javax.json.bind.annotation.JsonbProperty;

public class PlayerItem {
    private String playerId;

    public PlayerItem() {
    }

    public PlayerItem(String playerId) {
        this.playerId = playerId;
    }

    @JsonbProperty("playerid")
    public String getPlayerId() {
        return playerId;
    }

    @JsonbProperty("playerid")
    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }
}
