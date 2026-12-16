package com.svi.exceptions.mapper;

import com.svi.constant.ErrorMessage;
import com.svi.dto.response.ErrorResponse;
import com.svi.exceptions.RecordReadException;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class RecordReadExceptionMapper implements ExceptionMapper<RecordReadException> {
    @Override
    public Response toResponse(RecordReadException exception) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(ErrorMessage.UNEXPECTED_EXCEPTION))
                .build();
    }
}
