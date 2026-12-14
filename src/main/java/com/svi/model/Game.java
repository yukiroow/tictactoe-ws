package com.svi.model;

import java.util.List;
import java.util.UUID;

public class Game {
    private UUID gameId;
    private List<Move> moves;

    public Game(UUID gameId, List<Move> moves) {
        this.gameId = gameId;
        this.moves = moves;
    }

    public UUID getGameId() {
        return gameId;
    }

    public void setGameId(UUID gameId) {
        this.gameId = gameId;
    }

    public List<Move> getMoves() {
        return moves;
    }

    public void setMoves(List<Move> moves) {
        this.moves = moves;
    }
}
