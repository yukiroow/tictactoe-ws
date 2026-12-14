package com.svi.service;

import com.svi.dto.response.AllPlayersResponse;
import com.svi.model.Player;

import java.util.List;

public interface PlayerService {
    AllPlayersResponse getPlayers();
}
