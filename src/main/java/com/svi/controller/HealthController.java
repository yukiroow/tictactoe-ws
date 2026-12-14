package com.svi.controller;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/v1/health")
@ApplicationScoped
public class HealthController {
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getHealth() {
        // TODO: Implement
        return Response.ok().build();
    }
}
