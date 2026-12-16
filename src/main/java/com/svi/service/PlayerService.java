package com.svi.service;

import com.svi.dto.response.AllPlayersResponse;
import com.svi.dto.response.PlayerGamesResponse;

import java.util.UUID;

public interface PlayerService {
    AllPlayersResponse getPlayers();

    PlayerGamesResponse getPlayerGames(UUID playerId);
}
