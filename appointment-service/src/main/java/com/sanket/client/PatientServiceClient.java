package com.sanket.client;

import com.sanket.dto.PatientDTO;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/internal/patients")
@RegisterRestClient
@Produces(MediaType.APPLICATION_JSON)
public interface PatientServiceClient {

    @GET
    @Path("/{id}")
    PatientDTO getPatientById(@PathParam("id") Integer id);

    @GET
    @Path("/exists/{id}")
    Boolean checkPatientExists(@PathParam("id") Integer id);
}
