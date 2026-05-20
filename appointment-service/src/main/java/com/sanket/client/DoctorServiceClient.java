package com.sanket.client;

import com.sanket.dto.BlockedSlotDTO;
import com.sanket.dto.DoctorDTO;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import java.util.List;

@Path("/internal/doctors")
@RegisterRestClient
@Produces(MediaType.APPLICATION_JSON)
public interface DoctorServiceClient {

    @GET
    @Path("/{id}")
    DoctorDTO getDoctorById(@PathParam("id") Integer id);

    @GET
    @Path("/valid")
    List<DoctorDTO> getAllValidDoctors();

    @GET
    @Path("/{id}/exists")
    Boolean checkDoctorExists(@PathParam("id") Integer id);

    @GET
    @Path("/specialty/{specialty}")
    List<DoctorDTO> getDoctorsBySpecialty(@PathParam("specialty") String specialty);

    @GET
    @Path("/{id}/blocked-slots")
    List<BlockedSlotDTO> getBlockedSlots(@PathParam("id") Integer doctorId);

    @GET
    @Path("/search")
    List<DoctorDTO> searchDoctorsByName(@QueryParam("name") String name);
}
