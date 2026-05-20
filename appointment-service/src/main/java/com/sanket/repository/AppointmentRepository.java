package com.sanket.repository;

import com.sanket.entity.Appointment;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class AppointmentRepository implements PanacheRepository<Appointment> {

    public List<Appointment> findByPatientId(Integer patientId) {
        return list("patientId", patientId);
    }

    public List<Appointment> findByDoctorId(Integer doctorId) {
        return list("doctorId", doctorId);
    }
}
