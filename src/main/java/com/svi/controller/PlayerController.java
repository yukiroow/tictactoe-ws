package com.svi.controller;

import com.svi.constant.ValidationPattern;
import com.svi.service.PlayerService;

import javax.inject.Inject;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/v1/players")
public class PlayerController {
    private final PlayerService playerService;

    @Inject
    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @POST
    @Path("/{playerName}/resolve")
    @Produces(MediaType.APPLICATION_JSON)
    public Response resolvePlayer(@PathParam("playerName") @NotBlank @Pattern(regexp = ValidationPattern.PLAYER_NAME) String playerName) {
        return Response.ok(playerService.resolvePlayer(playerName)).build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPlayers(@QueryParam("page") @DefaultValue("1") @Min(1) int page,
                               @QueryParam("limit") @DefaultValue("10") @Min(1) int limit) {
        return Response.ok(playerService.getPlayers(page, limit)).build();
    }

    @GET
    @Path("/{playerid}/games")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPlayerGames(@PathParam("playerid") String playerid,
                                   @QueryParam("page") @DefaultValue("1") @Min(1) int page,
                                   @QueryParam("limit") @DefaultValue("10") @Min(1) int limit) {
        return Response.ok(playerService.getPlayerGames(playerid, page, limit)).build();
    }
}
