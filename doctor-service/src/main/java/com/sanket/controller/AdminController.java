package com.sanket.controller;

import com.sanket.dto.DoctorDTO;
import com.sanket.entity.Doctor;
import com.sanket.exception.DoctorException;
import com.sanket.service.DoctorService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

@Path("/admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AdminController {

    @Inject
    DoctorService doctorService;

    @POST
    @Path("/doctors")
    @RolesAllowed("admin")
    public Response registerDoctor(Doctor doctor) throws DoctorException {
        Doctor registered = doctorService.registerDoctor(doctor);
        return Response.status(Response.Status.CREATED).entity(doctorService.toDTO(registered)).build();
    }

    @DELETE
    @Path("/doctors/{id}/permission")
    @RolesAllowed("admin")
    public Response revokePermission(@PathParam("id") Integer doctorId) throws DoctorException {
        Doctor doctor = doctorService.revokePermission(doctorId);
        return Response.ok(doctorService.toDTO(doctor)).build();
    }

    @POST
    @Path("/doctors/{id}/permission")
    @RolesAllowed("admin")
    public Response grantPermission(@PathParam("id") Integer doctorId) throws DoctorException {
        Doctor doctor = doctorService.grantPermission(doctorId);
        return Response.ok(doctorService.toDTO(doctor)).build();
    }

    @GET
    @Path("/doctors")
    @RolesAllowed("admin")
    public Response getAllDoctors() throws DoctorException {
        List<Doctor> doctors = doctorService.getAllDoctors();
        List<DoctorDTO> dtos = doctors.stream().map(d -> doctorService.toDTO(d)).collect(Collectors.toList());
        return Response.ok(dtos).build();
    }
}
