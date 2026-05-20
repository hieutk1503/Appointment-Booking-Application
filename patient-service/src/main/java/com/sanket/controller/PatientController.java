package com.sanket.controller;

import com.sanket.dto.ForgetPasswordDTO;
import com.sanket.dto.PatientDTO;
import com.sanket.entity.Patient;
import com.sanket.exception.PasswordException;
import com.sanket.exception.PatientException;
import com.sanket.service.PatientService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/patients")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PatientController {

    @Inject
    PatientService patientService;

    @Inject
    JsonWebToken jwt;

    @POST
    @Path("/register")
    @PermitAll
    public Response registerPatient(@Valid Patient patient) throws PatientException {

        Patient saved = patientService.createPatient(patient);
        return Response.status(Response.Status.CREATED)
                .entity(patientService.toDTO(saved))
                .build();
    }

    @GET
    @Path("/me")
    @RolesAllowed({"patient", "admin"})
    public Response getPatientDetails() throws PatientException {

        Integer patientId = Integer.parseInt(jwt.getSubject());
        Patient patient = patientService.getPatientDetails(patientId);

        return Response.ok(patientService.toDTO(patient)).build();
    }

    @PUT
    @Path("/me")
    @RolesAllowed({"patient", "admin"})
    public Response updatePatient(Patient patient) throws PatientException {

        Integer patientId = Integer.parseInt(jwt.getSubject());
        Patient updated = patientService.updatePatient(patient, patientId);

        return Response.ok(patientService.toDTO(updated)).build();
    }

    @PUT
    @Path("/me/password")
    @RolesAllowed({"patient", "admin"})
    public Response forgetPassword(ForgetPasswordDTO dto) throws PasswordException {

        Integer patientId = Integer.parseInt(jwt.getSubject());
        Patient result = patientService.forgetPassword(patientId, dto);

        return Response.ok(patientService.toDTO(result)).build();
    }

    @GET
    @RolesAllowed("admin")
    public Response getAllPatients() {
        return Response.ok(patientService.getAllPatients()).build();
    }
}
