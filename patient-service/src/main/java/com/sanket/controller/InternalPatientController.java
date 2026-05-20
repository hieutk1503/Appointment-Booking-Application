package com.sanket.controller;

import com.sanket.dto.PatientDTO;
import com.sanket.entity.Patient;
import com.sanket.exception.PatientException;
import com.sanket.service.PatientService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Internal API endpoints for inter-service communication.
 * These endpoints are called by other microservices (appointment-service,
 * message-service, etc.) via Quarkus REST Client.
 *
 * In production, these should be secured with service-to-service auth
 * or network-level isolation. For now, they are open.
 */
@Path("/internal/patients")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InternalPatientController {

    @Inject
    PatientService patientService;

    @GET
    @Path("/{id}")
    public Response getPatientById(@PathParam("id") Integer id) throws PatientException {

        Patient patient = patientService.getPatientDetails(id);
        PatientDTO dto = patientService.toDTO(patient);

        return Response.ok(dto).build();
    }

    @GET
    @Path("/exists/{id}")
    public Response checkPatientExists(@PathParam("id") Integer id) {

        try {
            patientService.getPatientDetails(id);
            return Response.ok(true).build();
        } catch (PatientException e) {
            return Response.ok(false).build();
        }
    }
}
