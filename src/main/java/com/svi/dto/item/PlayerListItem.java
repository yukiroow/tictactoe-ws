package com.svi.dto.item;

import javax.json.bind.annotation.JsonbProperty;

public class PlayerListItem extends PlayerItem {
    private String playerName;

    public PlayerListItem() {
    }

    public PlayerListItem(String playerId, String playerName) {
        super(playerId);
        this.playerName = playerName;
    }

    @JsonbProperty(value = "playername", nillable = true)
    public String getPlayerName() {
        return playerName;
    }

    @JsonbProperty("playername")
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
}
