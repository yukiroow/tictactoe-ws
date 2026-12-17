package com.svi.dto.item;

import javax.json.bind.annotation.JsonbProperty;

public class GameItem {
    private String gameId;

    public GameItem() {
    }

    public GameItem(String gameId) {
        this.gameId = gameId;
    }

    @JsonbProperty("gameid")
    public String getGameId() {
        return gameId;
    }

    @JsonbProperty("gameid")
    public void setGameId(String gameId) {
        this.gameId = gameId;
    }
}
