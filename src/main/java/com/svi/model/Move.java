package com.svi.model;

import com.svi.enums.MoveSymbol;

import java.time.LocalDateTime;

public class Move {
    private Player player;
    private MoveSymbol symbol;
    private int moveLocation;
    private LocalDateTime dateSave;

    public Move(Player player, MoveSymbol symbol, int moveLocation, LocalDateTime dateSave) {
        this.player = player;
        this.symbol = symbol;
        this.moveLocation = moveLocation;
        this.dateSave = dateSave;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public MoveSymbol getSymbol() {
        return symbol;
    }

    public void setSymbol(MoveSymbol symbol) {
        this.symbol = symbol;
    }

    public int getMoveLocation() {
        return moveLocation;
    }

    public void setMoveLocation(int moveLocation) {
        this.moveLocation = moveLocation;
    }

    public LocalDateTime getDateSave() {
        return dateSave;
    }

    public void setDateSave(LocalDateTime dateSave) {
        this.dateSave = dateSave;
    }
}
