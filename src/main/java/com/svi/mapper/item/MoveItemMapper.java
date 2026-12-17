package com.svi.mapper.item;

import com.svi.constant.DateTimeFormat;
import com.svi.dto.item.MoveItem;
import com.svi.model.Move;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class MoveItemMapper {
    public MoveItem toMoveItem(UUID gameId, Move move) {
        return new MoveItem(
                gameId.toString(),
                move.getPlayer().getPlayerId().toString(),
                move.getPlayer().getPlayerName(),
                move.getSymbol().name(),
                move.getMoveLocation(),
                move.getDateSave().format(DateTimeFormat.RECORD_FORMATTER));
    }

    public List<MoveItem> toMoveItems(UUID gameId, List<Move> gameMoves) {
        List<MoveItem> moves = new ArrayList<>();
        for (Move move : gameMoves) {
            moves.add(toMoveItem(gameId, move));
        }
        return moves;
    }
}
