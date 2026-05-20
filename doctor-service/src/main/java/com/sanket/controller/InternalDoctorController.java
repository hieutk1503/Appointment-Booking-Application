package com.sanket.controller;

import com.sanket.dto.BlockedSlotDTO;
import com.sanket.dto.DoctorDTO;
import com.sanket.entity.Doctor;
import com.sanket.exception.DoctorException;
import com.sanket.service.DoctorService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Internal API for inter-service communication.
 */
@Path("/internal/doctors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InternalDoctorController {

    @Inject
    DoctorService doctorService;

    @GET
    @Path("/{id}")
    public Response getDoctorById(@PathParam("id") Integer id) throws DoctorException {
        Doctor doctor = doctorService.getDoctorDetails(id);
        return Response.ok(doctorService.toDTO(doctor)).build();
    }

    @GET
    @Path("/valid")
    public Response getAllValidDoctors() throws DoctorException {
        List<Doctor> doctors = doctorService.getAllValidDoctors();
        List<DoctorDTO> dtos = doctors.stream().map(d -> doctorService.toDTO(d)).collect(Collectors.toList());
        return Response.ok(dtos).build();
    }

    @GET
    @Path("/{id}/exists")
    public Response checkDoctorExists(@PathParam("id") Integer id) {
        try {
            doctorService.getDoctorDetails(id);
            return Response.ok(true).build();
        } catch (DoctorException e) {
            return Response.ok(false).build();
        }
    }

    @GET
    @Path("/specialty/{specialty}")
    public Response getDoctorsBySpecialty(@PathParam("specialty") String specialty) {
        List<Doctor> doctors = doctorService.findBySpecialty(specialty);
        List<DoctorDTO> dtos = doctors.stream()
                .filter(d -> d.getValidDoctor() != null && d.getValidDoctor())
                .map(d -> doctorService.toDTO(d))
                .collect(Collectors.toList());
        return Response.ok(dtos).build();
    }

    @GET
    @Path("/{id}/blocked-slots")
    public Response getBlockedSlots(@PathParam("id") Integer doctorId) {
        List<BlockedSlotDTO> slots = doctorService.getBlockedSlots(doctorId);
        return Response.ok(slots).build();
    }

    @GET
    @Path("/search")
    public Response searchDoctorsByName(@QueryParam("name") String name) {
        List<Doctor> doctors = doctorService.searchByName(name);
        List<DoctorDTO> dtos = doctors.stream()
                .map(d -> doctorService.toDTO(d))
                .collect(Collectors.toList());
        return Response.ok(dtos).build();
    }
}
