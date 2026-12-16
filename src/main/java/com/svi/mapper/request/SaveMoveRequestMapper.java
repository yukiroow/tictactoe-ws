package com.svi.mapper.request;

import com.svi.constant.DateTimeFormat;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.enums.MoveSymbol;
import com.svi.model.Move;
import com.svi.model.Player;

import javax.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.UUID;

@ApplicationScoped
public class SaveMoveRequestMapper {
    public UUID toGameId(SaveMoveRequest request) {
        return UUID.fromString(request.getGameId());
    }

    public Player toPlayer(SaveMoveRequest request) {
        return new Player(UUID.fromString(request.getPlayerId()), request.getPlayerName());
    }

    public Move toMove(SaveMoveRequest request, Player player) {
        LocalDateTime dateSave;
        try {
            dateSave = LocalDateTime.parse(request.getDateSave(), DateTimeFormat.RECORD_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid dateSave format", e);
        }
        return new Move(
                player,
                MoveSymbol.valueOf(request.getSymbol()),
                request.getLocation(),
                dateSave);
    }
}
