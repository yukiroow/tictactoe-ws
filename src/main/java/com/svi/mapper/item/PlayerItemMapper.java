package com.svi.mapper.item;

import com.svi.dto.item.PlayerItem;
import com.svi.dto.item.PlayerListItem;
import com.svi.model.Player;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class PlayerItemMapper {
    public PlayerItem toPlayerItem(Player player) {
        return new PlayerItem(player.getPlayerId().toString());
    }

    public List<PlayerListItem> toPlayerItems(List<Player> players) {
        List<PlayerListItem> items = new ArrayList<>();
        for (Player player : players) {
            items.add(new PlayerListItem(player.getPlayerId().toString(), player.getPlayerName()));
        }
        return items;
    }
}
