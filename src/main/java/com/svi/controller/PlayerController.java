package com.svi.controller;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.UUID;

@Path("/v1/players")
@ApplicationScoped
public class PlayerController {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPlayers() {
        // TODO: Implement
        return Response.ok().build();
    }

    @GET
    @Path("/{playerId}/games")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPlayerGames(@PathParam("playerId") UUID playerId) {
        // TODO: Implement
        return Response.ok().build();
    }
}
