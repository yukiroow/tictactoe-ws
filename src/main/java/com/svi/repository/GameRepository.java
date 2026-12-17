package com.svi.repository;

import com.svi.model.Game;
import com.svi.model.Lobby;
import com.svi.model.Move;
import com.svi.model.Player;

import java.util.UUID;

public interface GameRepository {
    UUID createLobby(String lobbyCode, UUID creatorId);

    Lobby findLatestLobby(String lobbyCode);

    Game getGame(UUID gameId);

    boolean saveGameMove(UUID gameId, Player player, Move gameMove);
}
