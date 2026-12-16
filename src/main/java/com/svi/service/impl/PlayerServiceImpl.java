package com.svi.service.impl;

import com.svi.constant.SuccessMessage;
import com.svi.dto.response.AllPlayersResponse;
import com.svi.mapper.item.PlayerItemMapper;
import com.svi.repository.PlayerRepository;
import com.svi.service.PlayerService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class PlayerServiceImpl implements PlayerService {
    private final PlayerRepository playerRepository;
    private final PlayerItemMapper playerItemMapper;

    @Inject
    public PlayerServiceImpl(PlayerRepository playerRepository, PlayerItemMapper playerItemMapper) {
        this.playerRepository = playerRepository;
        this.playerItemMapper = playerItemMapper;
    }

    @Override
    public AllPlayersResponse getPlayers() {
        return new AllPlayersResponse(
                playerItemMapper.toPlayerItems(playerRepository.getPlayers()),
                SuccessMessage.RECORDS_FOUND);
    }
}
