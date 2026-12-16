package com.svi.mapper.item;

import com.svi.dto.item.PlayerItem;
import com.svi.model.Player;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class PlayerItemMapper {
    public PlayerItem toPlayerItem(Player player) {
        return new PlayerItem(player.getPlayerId().toString());
    }

    public List<PlayerItem> toPlayerItems(List<Player> players) {
        List<PlayerItem> items = new ArrayList<>();
        for (Player player : players) {
            items.add(toPlayerItem(player));
        }
        return items;
    }
}
