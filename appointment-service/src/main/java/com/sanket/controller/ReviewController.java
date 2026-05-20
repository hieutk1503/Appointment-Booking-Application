package com.sanket.controller;

import com.sanket.entity.Review;
import com.sanket.exception.AppointmentException;
import com.sanket.exception.ReviewException;
import com.sanket.service.ReviewService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;
import java.util.List;
import java.util.Map;

@Path("/reviews")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReviewController {

    @Inject ReviewService reviewService;
    @Inject JsonWebToken jwt;

    @POST
    @RolesAllowed("patient")
    public Response createReview(Map<String, Object> body) throws ReviewException, AppointmentException {
        Integer patientId = Integer.parseInt(jwt.getSubject());
        Integer doctorId = (Integer) body.get("doctorId");
        Integer appointmentId = (Integer) body.get("appointmentId");
        String content = (String) body.get("reviewContent");
        float rating = ((Number) body.get("rating")).floatValue();
        Review review = reviewService.createReview(patientId, doctorId, appointmentId, content, rating);
        return Response.status(Response.Status.CREATED).entity(review).build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("patient")
    public Response updateReview(@PathParam("id") Integer id, Map<String, Object> body) throws ReviewException {
        String content = (String) body.get("reviewContent");
        float rating = ((Number) body.get("rating")).floatValue();
        Review review = reviewService.updateReview(id, content, rating);
        return Response.ok(review).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("patient")
    public Response deleteReview(@PathParam("id") Integer id) throws ReviewException {
        Integer patientId = Integer.parseInt(jwt.getSubject());
        Review deleted = reviewService.deleteReview(id, patientId);
        return Response.ok(deleted).build();
    }

    @GET
    @Path("/appointment/{appointmentId}")
    @RolesAllowed({"patient", "doctor"})
    public Response getReviewByAppointment(@PathParam("appointmentId") Integer appointmentId) throws ReviewException {
        Review review = reviewService.getReviewByAppointment(appointmentId);
        return Response.ok(review).build();
    }

    @GET
    @Path("/doctor/{doctorId}/rating")
    @PermitAll
    public Response getDoctorRating(@PathParam("doctorId") Integer doctorId) {
        try {
            Float rating = reviewService.getDoctorRating(doctorId);
            return Response.ok(Map.of("doctorId", doctorId, "rating", rating)).build();
        } catch (ReviewException e) {
            return Response.ok(Map.of("doctorId", doctorId, "rating", 0, "message", "No reviews yet")).build();
        }
    }

    @GET
    @Path("/doctor/{doctorId}")
    @PermitAll
    public Response getDoctorReviews(@PathParam("doctorId") Integer doctorId) {
        List<Review> reviews = reviewService.getDoctorReviews(doctorId);
        return Response.ok(reviews).build();
    }
}
