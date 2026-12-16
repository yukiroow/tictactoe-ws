package com.svi.service.impl;

import com.svi.constant.SuccessMessage;
import com.svi.dto.response.AllPlayersResponse;
import com.svi.mapper.item.PlayerItemMapper;
import com.svi.repository.PlayerRepository;
import com.svi.service.PlayerService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Objects;

@ApplicationScoped
public class PlayerServiceImpl implements PlayerService {
    private final PlayerRepository playerRepository;
    private final PlayerItemMapper playerItemMapper;

    public PlayerServiceImpl() {
        this.playerRepository = null;
        this.playerItemMapper = null;
    }

    @Inject
    public PlayerServiceImpl(PlayerRepository playerRepository, PlayerItemMapper playerItemMapper) {
        this.playerRepository = playerRepository;
        this.playerItemMapper = playerItemMapper;
    }

    @Override
    public AllPlayersResponse getPlayers() {
        return new AllPlayersResponse(
                Objects.requireNonNull(playerItemMapper)
                        .toPlayerItems(Objects.requireNonNull(playerRepository)
                                .getPlayers()),
                SuccessMessage.RECORDS_FOUND);
    }
}
