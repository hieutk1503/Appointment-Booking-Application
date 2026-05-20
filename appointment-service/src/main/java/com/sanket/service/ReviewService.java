package com.sanket.service;

import com.sanket.entity.Appointment;
import com.sanket.entity.Review;
import com.sanket.exception.AppointmentException;
import com.sanket.exception.ReviewException;
import com.sanket.repository.AppointmentRepository;
import com.sanket.repository.ReviewRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class ReviewService {

    @Inject ReviewRepository reviewRepository;
    @Inject AppointmentRepository appointmentRepository;

    @Transactional
    public Review createReview(Integer patientId, Integer doctorId, Integer appointmentId,
                               String content, float rating) throws ReviewException, AppointmentException {

        Appointment appointment = appointmentRepository.findById(Long.valueOf(appointmentId));
        if (appointment == null) throw new AppointmentException("Appointment not found: " + appointmentId);
        if (!appointment.getPatientId().equals(patientId))
            throw new AppointmentException("This appointment does not belong to you.");

        // Check appointment is COMPLETED
        if (!"COMPLETED".equals(appointment.getStatus())) {
            throw new AppointmentException("Chỉ có thể đánh giá lịch hẹn đã hoàn thành.");
        }

        // Check no existing review
        Review existing = reviewRepository.findByAppointmentId(appointmentId);
        if (existing != null) throw new ReviewException("Review already exists. Please edit instead.");

        Review review = new Review();
        review.setPatientId(patientId);
        review.setDoctorId(doctorId);
        review.setAppointmentId(appointmentId);
        review.setReviewContent(content);
        review.setRating(rating);
        reviewRepository.persist(review);
        return review;
    }

    @Transactional
    public Review updateReview(Integer reviewId, String content, float rating) throws ReviewException {
        Review review = reviewRepository.findById(Long.valueOf(reviewId));
        if (review == null) throw new ReviewException("Review not found: " + reviewId);
        review.setReviewContent(content);
        review.setRating(rating);
        reviewRepository.persist(review);
        return review;
    }

    @Transactional
    public Review deleteReview(Integer reviewId, Integer patientId) throws ReviewException {
        Review review = reviewRepository.findById(Long.valueOf(reviewId));
        if (review == null) throw new ReviewException("Review not found: " + reviewId);
        if (!review.getPatientId().equals(patientId))
            throw new ReviewException("You can only delete your own reviews.");
        reviewRepository.delete(review);
        return review;
    }

    public Review getReviewByAppointment(Integer appointmentId) throws ReviewException {
        Review review = reviewRepository.findByAppointmentId(appointmentId);
        if (review == null) throw new ReviewException("No review found for this appointment.");
        return review;
    }

    public Float getDoctorRating(Integer doctorId) throws ReviewException {
        List<Review> reviews = reviewRepository.findByDoctorId(doctorId);
        if (reviews.isEmpty()) throw new ReviewException("No reviews found for this doctor.");
        float total = 0;
        for (Review r : reviews) total += r.getRating();
        DecimalFormat df = new DecimalFormat("#.#");
        return Float.valueOf(df.format(total / reviews.size()));
    }

    public List<Review> getDoctorReviews(Integer doctorId) {
        return reviewRepository.findByDoctorId(doctorId);
    }
}
