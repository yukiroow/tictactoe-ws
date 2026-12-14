package com.svi.repository;

import com.svi.dto.response.GameResponse;
import com.svi.dto.response.PlayerGamesResponse;
import com.svi.model.Game;

import java.util.List;
import java.util.UUID;

public interface GameRepository {
    Game getGame(UUID gameId);

    List<Game> getPlayerGames(UUID playerId);
}
