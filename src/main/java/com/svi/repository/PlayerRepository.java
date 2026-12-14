package com.svi.repository;

import com.svi.dto.response.AllPlayersResponse;
import com.svi.model.Player;

import java.util.List;

public interface PlayerRepository {
    List<Player> getPlayers();
}
