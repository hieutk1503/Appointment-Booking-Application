package com.sanket.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.LocalDateTime;
import java.util.Map;

@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {
    @Override
    public Response toResponse(Exception e) {
        int status = Response.Status.BAD_REQUEST.getStatusCode();
        if (e instanceof AppointmentException || e instanceof ReviewException)
            status = Response.Status.BAD_REQUEST.getStatusCode();
        else if (!(e instanceof jakarta.validation.ConstraintViolationException))
            status = Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
        return Response.status(status).entity(Map.of(
                "timestamp", LocalDateTime.now().toString(), "status", status, "error", e.getMessage()
        )).build();
    }
}
