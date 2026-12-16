package com.svi.service.impl;

import com.svi.constant.SuccessMessage;
import com.svi.dto.item.PlayerGameItem;
import com.svi.dto.item.PlayerItem;
import com.svi.dto.response.AllPlayersResponse;
import com.svi.dto.response.PlayerGamesResponse;
import com.svi.mapper.item.PlayerGameItemMapper;
import com.svi.mapper.item.PlayerItemMapper;
import com.svi.repository.PlayerRepository;
import com.svi.service.PlayerService;
import com.svi.util.Pagination;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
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
    public AllPlayersResponse getPlayers(int page, int limit) {
        List<PlayerItem> players = playerItemMapper.toPlayerItems(playerRepository.getPlayers());
        return new AllPlayersResponse(
                Pagination.page(players, page, limit),
                SuccessMessage.RECORDS_FOUND,
                page,
                players.size());
    }

    @Override
    public PlayerGamesResponse getPlayerGames(UUID playerId, int page, int limit) {
        List<PlayerGameItem> games = playerGameItemMapper.toPlayerGameItems(
                playerRepository.getPlayerGames(playerId));
        return new PlayerGamesResponse(
                Pagination.page(games, page, limit),
                SuccessMessage.RECORDS_FOUND,
                page,
                games.size());
    }
}
