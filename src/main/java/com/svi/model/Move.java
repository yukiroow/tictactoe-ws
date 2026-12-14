package com.svi.model;

import com.svi.enums.MoveSymbol;

import java.time.Instant;

public class Move {
    private MoveSymbol symbol;
    private int moveLocation;
    private Instant dateSave;

    public Move(MoveSymbol symbol, int moveLocation, Instant dateSave) {
        this.symbol = symbol;
        this.moveLocation = moveLocation;
        this.dateSave = dateSave;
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

    public Instant getDateSave() {
        return dateSave;
    }

    public void setDateSave(Instant dateSave) {
        this.dateSave = dateSave;
    }
}
