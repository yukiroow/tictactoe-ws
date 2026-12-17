package com.svi.model;

import java.util.UUID;

public class Lobby {
    private final UUID gameId;
    private final UUID creatorId;

    public Lobby(UUID gameId, UUID creatorId) {
        this.gameId = gameId;
        this.creatorId = creatorId;
    }

    public UUID getGameId() {
        return gameId;
    }

    public UUID getCreatorId() {
        return creatorId;
    }
}
