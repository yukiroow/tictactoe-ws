package com.svi.mapper.item;

import com.svi.dto.item.GameItem;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class GameItemMapper {
    public GameItem toGameItem(UUID gameId) {
        return new GameItem(gameId.toString());
    }

    public List<GameItem> toGameItems(List<UUID> gameIds) {
        List<GameItem> games = new ArrayList<>();
        for (UUID gameId : gameIds) {
            games.add(toGameItem(gameId));
        }
        return games;
    }
}
