package com.svi.controller;

import com.svi.constant.ValidationPattern;
import com.svi.dto.request.CreateLobbyRequest;
import com.svi.dto.request.ResolveLobbyRequest;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.service.GameService;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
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

@Path("/v1/games")
public class GameController {
    private final GameService gameService;

    @Inject
    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGames(@QueryParam("page") @DefaultValue("1") @Min(1) int page,
                             @QueryParam("limit") @DefaultValue("10") @Min(1) int limit) {
        return Response.ok(gameService.getGames(page, limit)).build();
    }

    @GET
    @Path("/{gameid}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGame(@PathParam("gameid") String gameid,
                            @QueryParam("page") @DefaultValue("1") @Min(1) int page,
                            @QueryParam("limit") @DefaultValue("10") @Min(1) int limit) {
        return Response.ok(gameService.getGame(gameid, page, limit)).build();
    }

    @POST
    @Path("/create")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createLobby(@NotNull @Valid CreateLobbyRequest request) {
        return Response.ok(gameService.createLobby(request.getLobbyCode(), request.getPlayerId())).build();
    }

    @POST
    @Path("/{lobbyCode}/resolve")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response resolveLobby(@PathParam("lobbyCode") @NotBlank
                                 @Pattern(regexp = ValidationPattern.LOBBY_CODE) String lobbyCode,
                                 @NotNull @Valid ResolveLobbyRequest request) {
        return Response.ok(gameService.resolveLobby(lobbyCode, request.getPlayerId())).build();
    }

    @POST
    @Path("/save")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response saveGameMove(@NotNull @Valid SaveMoveRequest request) {
        return Response.ok(gameService.saveMove(request)).build();
    }
}
