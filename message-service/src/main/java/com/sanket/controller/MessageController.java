package com.sanket.controller;

import com.sanket.entity.Message;
import com.sanket.service.MessageService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;
import java.util.List;
import java.util.Map;

@Path("/messages")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MessageController {

    @Inject MessageService messageService;
    @Inject JsonWebToken jwt;

    @POST
    @Path("/patient-to-doctor")
    @RolesAllowed("patient")
    public Response sendFromPatientToDoctor(Map<String, Object> body) {
        Integer patientId = Integer.parseInt(jwt.getSubject());
        Integer doctorId = (Integer) body.get("doctorId");
        String content = (String) body.get("messageContent");
        Message msg = messageService.sendFromPatientToDoctor(patientId, doctorId, content);
        return Response.ok(msg).build();
    }

    @POST
    @Path("/doctor-to-patient")
    @RolesAllowed("doctor")
    public Response sendFromDoctorToPatient(Map<String, Object> body) {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        Integer patientId = (Integer) body.get("patientId");
        String content = (String) body.get("messageContent");
        Message msg = messageService.sendFromDoctorToPatient(doctorId, patientId, content);
        return Response.ok(msg).build();
    }

    @GET
    @Path("/conversation/{doctorId}")
    @RolesAllowed("patient")
    public Response getPatientConversation(@PathParam("doctorId") Integer doctorId) {
        Integer patientId = Integer.parseInt(jwt.getSubject());
        List<Message> messages = messageService.getConversation(patientId, doctorId);
        return Response.ok(messages).build();
    }

    @GET
    @Path("/conversation/patient/{patientId}")
    @RolesAllowed("doctor")
    public Response getDoctorConversation(@PathParam("patientId") Integer patientId) {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        List<Message> messages = messageService.getConversation(patientId, doctorId);
        return Response.ok(messages).build();
    }

    @GET
    @Path("/doctor/contacts")
    @RolesAllowed("doctor")
    public Response getDoctorContacts() {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        return Response.ok(messageService.getDoctorContacts(doctorId)).build();
    }

    @GET
    @Path("/patient/contacts")
    @RolesAllowed("patient")
    public Response getPatientContacts() {
        Integer patientId = Integer.parseInt(jwt.getSubject());
        return Response.ok(messageService.getPatientContacts(patientId)).build();
    }
}
