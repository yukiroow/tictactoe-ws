package com.svi.mapper.exception;

import com.svi.constant.ErrorMessage;
import com.svi.dto.response.ErrorResponse;
import com.svi.exceptions.InvalidPositionException;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class InvalidPositionExceptionMapper implements ExceptionMapper<InvalidPositionException> {
    @Override
    public Response toResponse(InvalidPositionException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ErrorMessage.RECORD_COULD_NOT_BE_SAVED))
                .build();
    }
}
