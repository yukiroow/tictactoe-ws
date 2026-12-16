package com.svi.dto.item;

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

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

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

    public String getDateSave() {
        return dateSave;
    }

    public void setDateSave(String dateSave) {
        this.dateSave = dateSave;
    }
}
