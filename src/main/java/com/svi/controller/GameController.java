package com.svi.controller;

import com.svi.dto.request.SaveMoveRequest;
import com.svi.mapper.request.SaveMoveRequestMapper;
import com.svi.model.Player;
import com.svi.service.GameService;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.UUID;

@Path("/v1/games")
public class GameController {
    private final GameService gameService;
    private final SaveMoveRequestMapper saveMoveRequestMapper;

    @Inject
    public GameController(GameService gameService, SaveMoveRequestMapper saveMoveRequestMapper) {
        this.gameService = gameService;
        this.saveMoveRequestMapper = saveMoveRequestMapper;
    }

    @GET
    @Path("{gameid}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGame(@PathParam("gameid") UUID gameid,
                            @QueryParam("page") @DefaultValue("1") @Min(1) int page,
                            @QueryParam("limit") @DefaultValue("10") @Min(1) int limit) {
        return Response.ok(gameService.getGame(gameid, page, limit)).build();
    }

    @POST
    @Path("/save")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response saveGameMove(@NotNull @Valid SaveMoveRequest request) {
        Player player = saveMoveRequestMapper.toPlayer(request);
        return Response.ok(gameService.saveMove(
                saveMoveRequestMapper.toGameId(request),
                player,
                saveMoveRequestMapper.toMove(request, player))).build();
    }
}
