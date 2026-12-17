package com.svi.service.impl;

import com.svi.constant.SuccessMessage;
import com.svi.dto.item.PlayerGameItem;
import com.svi.dto.item.PlayerItem;
import com.svi.dto.item.PlayerListItem;
import com.svi.dto.response.AllPlayersResponse;
import com.svi.dto.response.PlayerGamesResponse;
import com.svi.exceptions.InvalidUuidException;
import com.svi.mapper.item.PlayerGameItemMapper;
import com.svi.mapper.item.PlayerItemMapper;
import com.svi.repository.PlayerRepository;
import com.svi.service.PlayerService;
import com.svi.util.Pagination;
import com.svi.util.UuidUtil;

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
    public PlayerItem resolvePlayer(String playerName) {
        return playerItemMapper.toPlayerItem(playerRepository.findOrCreatePlayer(playerName.trim()));
    }

    @Override
    public AllPlayersResponse getPlayers(int page, int limit) {
        List<PlayerListItem> players = playerItemMapper.toPlayerItems(playerRepository.getPlayers());
        return new AllPlayersResponse(
                Pagination.page(players, page, limit),
                SuccessMessage.RECORDS_FOUND,
                page,
                players.size());
    }

    @Override
    public PlayerGamesResponse getPlayerGames(String playerId, int page, int limit) {
        UUID id = UuidUtil.parse(playerId).orElseThrow(InvalidUuidException::new);
        List<PlayerGameItem> games = playerGameItemMapper.toPlayerGameItems(
                playerRepository.getPlayerGames(id));
        return new PlayerGamesResponse(
                Pagination.page(games, page, limit),
                SuccessMessage.RECORDS_FOUND,
                page,
                games.size());
    }
}
