package com.sanket.client;

import com.sanket.dto.DoctorDTO;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/internal/doctors")
@RegisterRestClient
@Produces(MediaType.APPLICATION_JSON)
public interface DoctorServiceClient {
    @GET @Path("/{id}") DoctorDTO getDoctorById(@PathParam("id") Integer id);
}
