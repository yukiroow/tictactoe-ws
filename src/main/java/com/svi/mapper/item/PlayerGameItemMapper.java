package com.svi.mapper.item;

import com.svi.dto.item.PlayerGameItem;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class PlayerGameItemMapper {
    public PlayerGameItem toPlayerGameItem(UUID gameId) {
        return new PlayerGameItem(gameId.toString());
    }

    public List<PlayerGameItem> toPlayerGameItems(List<UUID> gameIds) {
        List<PlayerGameItem> games = new ArrayList<>();
        for (UUID gameId : gameIds) {
            games.add(toPlayerGameItem(gameId));
        }
        return games;
    }
}
