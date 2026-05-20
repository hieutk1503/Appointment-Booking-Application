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
        String message = exception.getMessage();

        if (exception instanceof LoginException) {
            status = Response.Status.UNAUTHORIZED.getStatusCode();
        } else if (exception instanceof PatientException) {
            status = Response.Status.BAD_REQUEST.getStatusCode();
        } else if (exception instanceof PasswordException) {
            status = Response.Status.BAD_REQUEST.getStatusCode();
        } else if (exception instanceof jakarta.validation.ConstraintViolationException) {
            status = Response.Status.BAD_REQUEST.getStatusCode();
            message = "Validation error: " + exception.getMessage();
        } else {
            status = Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
        }

        Map<String, Object> errorBody = Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "status", status,
                "error", message
        );

        return Response.status(status).entity(errorBody).build();
    }
}
