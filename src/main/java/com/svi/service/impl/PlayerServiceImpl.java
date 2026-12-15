package com.svi.service.impl;

import com.svi.dto.response.AllPlayersResponse;
import com.svi.dto.item.PlayerItem;
import com.svi.model.Player;
import com.svi.repository.PlayerRepository;
import com.svi.service.PlayerService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class PlayerServiceImpl implements PlayerService {
    private static final String RECORDS_FOUND = "Records found.";

    @Inject
    private PlayerRepository playerRepository;

    @Override
    public AllPlayersResponse getPlayers() {
        List<PlayerItem> players = new ArrayList<>();
        for (Player player : playerRepository.getPlayers()) {
            players.add(new PlayerItem(player.getPlayerId().toString()));
        }
        return new AllPlayersResponse(players, RECORDS_FOUND);
    }
}
