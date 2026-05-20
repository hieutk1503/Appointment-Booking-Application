package com.sanket.controller;

import com.sanket.client.DoctorServiceClient;
import com.sanket.dto.DoctorDTO;
import com.sanket.entity.Appointment;
import com.sanket.exception.AppointmentException;
import com.sanket.service.AppointmentService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Path("/appointments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AppointmentController {

    @Inject AppointmentService appointmentService;
    @Inject JsonWebToken jwt;
    @Inject @RestClient DoctorServiceClient doctorServiceClient;

    @POST
    @RolesAllowed("patient")
    public Response bookAppointment(Map<String, Object> body) throws AppointmentException {
        Integer patientId = Integer.parseInt(jwt.getSubject());
        Integer doctorId = (Integer) body.get("doctorId");
        LocalDateTime dateTime = LocalDateTime.parse((String) body.get("appointmentDateAndTime"));
        String symptoms = (String) body.get("symptoms");
        Appointment appointment = appointmentService.bookAppointment(patientId, doctorId, dateTime, symptoms);
        return Response.status(Response.Status.CREATED).entity(appointment).build();
    }

    @GET
    @Path("/patient")
    @RolesAllowed("patient")
    public Response getMyAppointments() throws AppointmentException {
        Integer patientId = Integer.parseInt(jwt.getSubject());
        return Response.ok(appointmentService.getPatientAppointments(patientId)).build();
    }

    @GET
    @Path("/doctor/upcoming")
    @RolesAllowed("doctor")
    public Response getUpcomingAppointments() throws AppointmentException {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        return Response.ok(appointmentService.getUpcomingAppointments(doctorId)).build();
    }

    @GET
    @Path("/doctor/past")
    @RolesAllowed("doctor")
    public Response getPastAppointments() throws AppointmentException {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        return Response.ok(appointmentService.getPastAppointments(doctorId)).build();
    }

    @GET
    @Path("/doctor/all")
    @RolesAllowed("doctor")
    public Response getAllDoctorAppointments() throws AppointmentException {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        return Response.ok(appointmentService.getDoctorAppointments(doctorId)).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("patient")
    public Response cancelAppointment(@PathParam("id") Integer id) throws AppointmentException {
        Integer patientId = Integer.parseInt(jwt.getSubject());
        Appointment cancelled = appointmentService.cancelAppointment(id, patientId);
        return Response.ok(cancelled).build();
    }

    @DELETE
    @Path("/doctor/{id}")
    @RolesAllowed("doctor")
    public Response doctorCancelAppointment(@PathParam("id") Integer id) throws AppointmentException {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        Appointment cancelled = appointmentService.doctorCancelAppointment(id, doctorId);
        return Response.ok(cancelled).build();
    }

    @PUT
    @Path("/{id}/status")
    @RolesAllowed("doctor")
    public Response updateAppointmentStatus(@PathParam("id") Integer id, Map<String, String> body)
            throws AppointmentException {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        String newStatus = body.get("status");
        Appointment updated = appointmentService.updateAppointmentStatus(id, doctorId, newStatus);
        return Response.ok(updated).build();
    }

    @GET
    @Path("/available/{doctorId}")
    @RolesAllowed({"patient", "admin"})
    public Response getAvailableTiming(@PathParam("doctorId") Integer doctorId) throws AppointmentException {
        List<LocalDateTime> slots = appointmentService.getAvailableTimingForDoctor(doctorId);
        return Response.ok(slots).build();
    }

    @GET
    @Path("/doctors")
    @RolesAllowed({"patient", "admin"})
    public Response getAllValidDoctors() {
        List<DoctorDTO> doctors = doctorServiceClient.getAllValidDoctors();
        return Response.ok(doctors).build();
    }

    @GET
    @Path("/doctors/specialty/{specialty}")
    @RolesAllowed({"patient", "admin"})
    public Response getDoctorsBySpecialty(@PathParam("specialty") String specialty) {
        List<DoctorDTO> doctors = appointmentService.getDoctorsBySpecialty(specialty);
        return Response.ok(doctors).build();
    }

    @GET
    @Path("/upcoming-tomorrow")
    @PermitAll
    public Response getUpcomingTomorrowAppointments() {
        List<Appointment> appointments = appointmentService.getUpcomingTomorrow();
        return Response.ok(appointments).build();
    }

    @GET
    @Path("/doctors/search")
    @RolesAllowed({"patient", "admin"})
    public Response searchDoctorsByName(@QueryParam("name") String name) {
        List<DoctorDTO> doctors = appointmentService.searchDoctorsByName(name);
        return Response.ok(doctors).build();
    }
}
