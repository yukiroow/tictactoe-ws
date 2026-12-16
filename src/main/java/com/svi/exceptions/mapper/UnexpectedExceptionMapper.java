package com.svi.exceptions.mapper;

import com.svi.constant.ErrorMessage;
import com.svi.dto.response.ErrorResponse;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class UnexpectedExceptionMapper implements ExceptionMapper<Exception> {
    @Override
    public Response toResponse(Exception exception) {
        if (exception instanceof WebApplicationException) {
            return Response.fromResponse(((WebApplicationException) exception).getResponse())
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new ErrorResponse(ErrorMessage.UNEXPECTED_EXCEPTION))
                    .build();
        }
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ErrorMessage.UNEXPECTED_EXCEPTION))
                .build();
    }
}
