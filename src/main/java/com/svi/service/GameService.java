package com.svi.service;

import com.svi.dto.response.GameResponse;
import com.svi.dto.response.SaveMoveResponse;
import com.svi.model.Move;
import com.svi.model.Player;

import java.util.UUID;

public interface GameService {
    GameResponse getGame(UUID gameId, int page, int limit);

    SaveMoveResponse saveMove(UUID gameId, Player player, Move move);
}
