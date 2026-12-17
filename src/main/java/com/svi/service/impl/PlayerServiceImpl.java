package com.svi.service.impl;

import com.svi.constant.SuccessMessage;
import com.svi.dto.item.PlayerItem;
import com.svi.dto.response.AllPlayersResponse;
import com.svi.dto.response.GamesResponse;
import com.svi.exceptions.InvalidUuidException;
import com.svi.mapper.item.GameItemMapper;
import com.svi.mapper.item.PlayerItemMapper;
import com.svi.model.Player;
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
    private final GameItemMapper gameItemMapper;

    @Inject
    public PlayerServiceImpl(PlayerRepository playerRepository, PlayerItemMapper playerItemMapper,
                             GameItemMapper gameItemMapper) {
        this.playerRepository = playerRepository;
        this.playerItemMapper = playerItemMapper;
        this.gameItemMapper = gameItemMapper;
    }

    @Override
    public PlayerItem resolvePlayer(String playerName) {
        return playerItemMapper.toPlayerItem(playerRepository.findOrCreatePlayer(playerName.trim()));
    }

    @Override
    public AllPlayersResponse getPlayers(int page, int limit) {
        List<Player> players = playerRepository.getPlayers();
        return new AllPlayersResponse(
                playerItemMapper.toPlayerItems(Pagination.page(players, page, limit)),
                SuccessMessage.RECORDS_FOUND,
                page,
                players.size());
    }

    @Override
    public GamesResponse getPlayerGames(String playerId, int page, int limit) {
        UUID id = UuidUtil.parse(playerId).orElseThrow(InvalidUuidException::new);
        List<UUID> gameIds = playerRepository.getPlayerGames(id);
        return new GamesResponse(
                gameItemMapper.toGameItems(Pagination.page(gameIds, page, limit)),
                SuccessMessage.RECORDS_FOUND,
                page,
                gameIds.size());
    }
}
