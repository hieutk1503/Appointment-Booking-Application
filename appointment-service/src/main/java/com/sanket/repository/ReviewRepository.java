package com.sanket.repository;

import com.sanket.entity.Review;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class ReviewRepository implements PanacheRepository<Review> {

    public List<Review> findByDoctorId(Integer doctorId) {
        return list("doctorId", doctorId);
    }

    public Review findByAppointmentId(Integer appointmentId) {
        return find("appointmentId", appointmentId).firstResult();
    }

    public List<Review> findByPatientId(Integer patientId) {
        return list("patientId", patientId);
    }
}
