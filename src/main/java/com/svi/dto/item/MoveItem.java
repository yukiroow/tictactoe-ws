package com.svi.dto.item;

import javax.json.bind.annotation.JsonbProperty;

public class MoveItem {
    private String gameId;
    private String playerId;
    private String playerName;
    private String symbol;
    private int location;
    private String dateSave;

    public MoveItem() {
    }

    public MoveItem(String gameId, String playerId, String playerName, String symbol, int location, String dateSave) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.playerName = playerName;
        this.symbol = symbol;
        this.location = location;
        this.dateSave = dateSave;
    }

    @JsonbProperty("gameid")
    public String getGameId() {
        return gameId;
    }

    @JsonbProperty("gameid")
    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    @JsonbProperty("playerid")
    public String getPlayerId() {
        return playerId;
    }

    @JsonbProperty("playerid")
    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    @JsonbProperty("playername")
    public String getPlayerName() {
        return playerName;
    }

    @JsonbProperty("playername")
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public int getLocation() {
        return location;
    }

    public void setLocation(int location) {
        this.location = location;
    }

    @JsonbProperty("datesave")
    public String getDateSave() {
        return dateSave;
    }

    @JsonbProperty("datesave")
    public void setDateSave(String dateSave) {
        this.dateSave = dateSave;
    }
}
