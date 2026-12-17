package com.svi.service;

import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.GameResponse;
import com.svi.dto.response.SaveMoveResponse;

public interface GameService {
    GameResponse getGame(String gameId, int page, int limit);

    SaveMoveResponse saveMove(SaveMoveRequest request);
}
