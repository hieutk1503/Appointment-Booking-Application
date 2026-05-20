package com.sanket.controller;

import com.sanket.dto.BlockedSlotDTO;
import com.sanket.dto.ChangePasswordDTO;
import com.sanket.dto.DoctorDTO;
import com.sanket.entity.BlockedSlot;
import com.sanket.entity.Doctor;
import com.sanket.exception.DoctorException;
import com.sanket.service.DoctorService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Path("/doctors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DoctorController {

    @Inject
    DoctorService doctorService;

    @Inject
    JsonWebToken jwt;

    @GET
    @Path("/me")
    @RolesAllowed("doctor")
    public Response getDoctorDetails() throws DoctorException {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        Doctor doctor = doctorService.getDoctorDetails(doctorId);
        return Response.ok(doctorService.toDTO(doctor)).build();
    }

    @PUT
    @Path("/me")
    @RolesAllowed("doctor")
    public Response updateDoctorProfile(Doctor update) throws DoctorException {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        Doctor updated = doctorService.updateDoctorProfile(doctorId, update);
        return Response.ok(doctorService.toDTO(updated)).build();
    }

    @PUT
    @Path("/me/password")
    @RolesAllowed("doctor")
    public Response changePassword(ChangePasswordDTO dto) throws DoctorException {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        doctorService.changePassword(doctorId, dto.getOldPassword(), dto.getNewPassword());
        return Response.ok(Map.of("message", "Đổi mật khẩu thành công")).build();
    }

    // ─── Blocked Slots ──────────────────────────────

    @GET
    @Path("/me/blocked-slots")
    @RolesAllowed("doctor")
    public Response getBlockedSlots() {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        List<BlockedSlotDTO> slots = doctorService.getBlockedSlots(doctorId);
        return Response.ok(slots).build();
    }

    @POST
    @Path("/me/blocked-slots")
    @RolesAllowed("doctor")
    public Response blockSlot(Map<String, String> body) throws DoctorException {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        LocalDateTime dateTime = LocalDateTime.parse(body.get("blockedDateTime"));
        String reason = body.get("reason");
        BlockedSlot slot = doctorService.blockSlot(doctorId, dateTime, reason);
        return Response.status(Response.Status.CREATED)
                .entity(new BlockedSlotDTO(slot.getBlockedSlotId(), slot.getDoctorId(), slot.getBlockedDateTime(), slot.getReason()))
                .build();
    }

    @DELETE
    @Path("/me/blocked-slots/{id}")
    @RolesAllowed("doctor")
    public Response unblockSlot(@PathParam("id") Integer id) throws DoctorException {
        Integer doctorId = Integer.parseInt(jwt.getSubject());
        doctorService.unblockSlot(doctorId, id);
        return Response.ok(Map.of("message", "Đã mở khoá khung giờ")).build();
    }
}
