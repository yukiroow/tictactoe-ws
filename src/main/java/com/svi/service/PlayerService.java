package com.svi.service;

import com.svi.dto.item.PlayerItem;
import com.svi.dto.response.AllPlayersResponse;
import com.svi.dto.response.GamesResponse;

public interface PlayerService {
    PlayerItem resolvePlayer(String playerName);

    AllPlayersResponse getPlayers(int page, int limit);

    GamesResponse getPlayerGames(String playerId, int page, int limit);
}
