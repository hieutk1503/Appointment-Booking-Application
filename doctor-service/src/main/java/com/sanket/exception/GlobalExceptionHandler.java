package com.sanket.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.LocalDateTime;
import java.util.Map;

@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {
    @Override
    public Response toResponse(Exception exception) {
        int status = Response.Status.BAD_REQUEST.getStatusCode();
        if (exception instanceof LoginException) status = Response.Status.UNAUTHORIZED.getStatusCode();
        else if (exception instanceof DoctorException) status = Response.Status.BAD_REQUEST.getStatusCode();
        else if (!(exception instanceof jakarta.validation.ConstraintViolationException))
            status = Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
        return Response.status(status).entity(Map.of(
                "timestamp", LocalDateTime.now().toString(), "status", status, "error", exception.getMessage()
        )).build();
    }
}
