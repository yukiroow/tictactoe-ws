package com.svi.service;

import com.svi.dto.item.PlayerGameItem;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.GameResponse;
import com.svi.dto.response.SaveMoveResponse;

public interface GameService {
    PlayerGameItem createLobby(String lobbyCode, String creatorId);

    PlayerGameItem resolveLobby(String lobbyCode, String joinerId);

    GameResponse getGame(String gameId, int page, int limit);

    SaveMoveResponse saveMove(SaveMoveRequest request);
}
