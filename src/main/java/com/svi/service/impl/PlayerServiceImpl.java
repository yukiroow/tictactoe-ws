package com.svi.service.impl;

import com.svi.constant.SuccessMessage;
import com.svi.dto.response.AllPlayersResponse;
import com.svi.dto.response.PlayerGamesResponse;
import com.svi.mapper.item.PlayerGameItemMapper;
import com.svi.mapper.item.PlayerItemMapper;
import com.svi.repository.PlayerRepository;
import com.svi.service.PlayerService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.UUID;

@ApplicationScoped
public class PlayerServiceImpl implements PlayerService {
    private final PlayerRepository playerRepository;
    private final PlayerItemMapper playerItemMapper;
    private final PlayerGameItemMapper playerGameItemMapper;

    @Inject
    public PlayerServiceImpl(PlayerRepository playerRepository, PlayerItemMapper playerItemMapper,
                             PlayerGameItemMapper playerGameItemMapper) {
        this.playerRepository = playerRepository;
        this.playerItemMapper = playerItemMapper;
        this.playerGameItemMapper = playerGameItemMapper;
    }

    @Override
    public AllPlayersResponse getPlayers() {
        return new AllPlayersResponse(
                playerItemMapper.toPlayerItems(playerRepository.getPlayers()),
                SuccessMessage.RECORDS_FOUND);
    }

    @Override
    public PlayerGamesResponse getPlayerGames(UUID playerId) {
        return new PlayerGamesResponse(
                playerGameItemMapper.toPlayerGameItems(playerRepository.getPlayerGames(playerId)),
                SuccessMessage.RECORDS_FOUND);
    }
}
