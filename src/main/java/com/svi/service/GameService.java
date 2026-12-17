package com.svi.service;

import com.svi.dto.item.GameItem;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.GameResponse;
import com.svi.dto.response.GamesResponse;
import com.svi.dto.response.SaveMoveResponse;

public interface GameService {
    GameItem createLobby(String lobbyCode, String creatorId);

    GameItem resolveLobby(String lobbyCode, String joinerId);

    GamesResponse getGames(int page, int limit);

    GameResponse getGame(String gameId, int page, int limit);

    SaveMoveResponse saveMove(SaveMoveRequest request);
}
