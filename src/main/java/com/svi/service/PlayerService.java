package com.svi.service;

import com.svi.dto.response.AllPlayersResponse;
import com.svi.dto.response.PlayerGamesResponse;

import java.util.UUID;

public interface PlayerService {
    AllPlayersResponse getPlayers(int page, int limit);

    PlayerGamesResponse getPlayerGames(UUID playerId, int page, int limit);
}
