package com.sanket.controller;

import com.sanket.dto.LoginDTO;
import com.sanket.dto.LoginResponse;
import com.sanket.exception.LoginException;
import com.sanket.service.AuthService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthController {

    @Inject
    AuthService authService;

    @POST
    @Path("/login")
    public Response loginDoctor(LoginDTO loginDTO) throws LoginException {
        LoginResponse result = authService.login(loginDTO);
        return Response.ok(result).build();
    }
}
