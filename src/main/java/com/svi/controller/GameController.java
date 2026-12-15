package com.svi.controller;

import com.svi.constant.ErrorMessage;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.ErrorResponse;
import com.svi.enums.MoveSymbol;
import com.svi.exceptions.RecordNotFoundException;
import com.svi.model.Move;
import com.svi.model.Player;
import com.svi.service.GameService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.UUID;

@Path("/v1/games")
@ApplicationScoped
public class GameController {
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Inject
    private GameService gameService;

    @GET
    @Path("{gameId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGame(@PathParam("gameId") UUID gameId) {
        try {
            return Response.ok(gameService.getGame(gameId)).build();
        } catch (RecordNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse(ErrorMessage.RECORD_NOT_FOUND))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse(ErrorMessage.UNEXPECTED_EXCEPTION))
                    .build();
        }
    }

    @POST
    @Path("/save")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response saveGameMove(SaveMoveRequest request) {
        if (!isValid(request)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(ErrorMessage.RECORD_COULD_NOT_BE_SAVED))
                    .build();
        }

        try {
            UUID gameId = UUID.fromString(request.getGameId());
            Player player = new Player(UUID.fromString(request.getPlayerId()));
            MoveSymbol symbol = MoveSymbol.valueOf(request.getSymbol());
            LocalDateTime dateSave = LocalDateTime.parse(request.getDateSave(), DATE_FORMATTER);
            Move move = new Move(player, symbol, request.getLocation(), dateSave);
            return Response.ok(gameService.saveMove(gameId, player, move)).build();
        } catch (IllegalArgumentException | DateTimeParseException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(ErrorMessage.RECORD_COULD_NOT_BE_SAVED))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse(ErrorMessage.UNEXPECTED_EXCEPTION))
                    .build();
        }
    }

    private boolean isValid(SaveMoveRequest request) {
        return request != null
                && request.getGameId() != null
                && request.getPlayerId() != null
                && request.getSymbol() != null
                && request.getDateSave() != null;
    }
}
