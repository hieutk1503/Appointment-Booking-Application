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
        int status = e instanceof jakarta.ws.rs.WebApplicationException
                ? ((jakarta.ws.rs.WebApplicationException) e).getResponse().getStatus()
                : Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
        return Response.status(status).entity(Map.of(
                "timestamp", LocalDateTime.now().toString(), "status", status, "error", e.getMessage()
        )).build();
    }
}
