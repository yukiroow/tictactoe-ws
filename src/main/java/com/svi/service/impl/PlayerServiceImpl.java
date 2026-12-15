package com.svi.service.impl;

import com.svi.constant.SuccessMessage;
import com.svi.dto.response.AllPlayersResponse;
import com.svi.dto.item.PlayerItem;
import com.svi.model.Player;
import com.svi.repository.PlayerRepository;
import com.svi.service.PlayerService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Singleton;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class PlayerServiceImpl implements PlayerService {
    private final PlayerRepository playerRepository;

    public PlayerServiceImpl() {
        this.playerRepository = null;
    }

    @Inject
    public PlayerServiceImpl(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Override
    public AllPlayersResponse getPlayers() {
        List<PlayerItem> players = new ArrayList<>();
        for (Player player : playerRepository.getPlayers()) {
            players.add(new PlayerItem(player.getPlayerId().toString()));
        }
        return new AllPlayersResponse(players, SuccessMessage.RECORDS_FOUND);
    }
}
