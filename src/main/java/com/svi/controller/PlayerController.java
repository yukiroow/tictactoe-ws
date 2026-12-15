package com.svi.controller;

import com.svi.service.GameService;
import com.svi.service.PlayerService;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.UUID;

@Path("/v1/players")
public class PlayerController {
    private final PlayerService playerService;
    private final GameService gameService;

    @Inject
    public PlayerController(PlayerService playerService, GameService gameService) {
        this.playerService = playerService;
        this.gameService = gameService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPlayers() {
        return Response.ok(playerService.getPlayers()).build();
    }

    @GET
    @Path("/{playerId}/games")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPlayerGames(@PathParam("playerId") UUID playerId) {
        return Response.ok(gameService.getPlayerGames(playerId)).build();
    }
}
