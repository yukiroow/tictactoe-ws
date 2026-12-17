package com.svi.service;

import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.GameResponse;
import com.svi.dto.response.SaveMoveResponse;

import java.util.UUID;

public interface GameService {
    GameResponse getGame(UUID gameId, int page, int limit);

    SaveMoveResponse saveMove(SaveMoveRequest request);
}
