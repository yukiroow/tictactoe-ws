package com.svi.controller;

import com.svi.model.Move;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.UUID;

@Path("/v1/games")
@ApplicationScoped
public class GameController {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGames() {
        // TODO: Implement
        return Response.ok().build();
    }

    @GET
    @Path("{gameId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGame(@PathParam("gameId") UUID gameId) {
        // TODO: Implement
        return Response.ok().build();
    }

    @POST
    @Path("/save")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response saveGame(Move move) {
        // TODO: Implement
        return Response.ok().build();
    }
}
