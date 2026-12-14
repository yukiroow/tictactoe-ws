package com.svi.controller;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("players")
@ApplicationScoped
public class PlayerController {
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("hello")
    public Response getGreeting() {
        return Response.ok("Anya Ngay!").build();
    }
}
