package com.sanket.repository;

import com.sanket.entity.Message;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class MessageRepository implements PanacheRepository<Message> {

    public List<Message> findByPatientIdAndDoctorId(Integer patientId, Integer doctorId) {
        return list("patientId = ?1 and doctorId = ?2", patientId, doctorId);
    }

    public List<Integer> findDistinctPatientIdsByDoctorId(Integer doctorId) {
        return list("doctorId", doctorId).stream()
                .map(Message::getPatientId)
                .distinct()
                .collect(Collectors.toList());
    }

    public List<Integer> findDistinctDoctorIdsByPatientId(Integer patientId) {
        return list("patientId", patientId).stream()
                .map(Message::getDoctorId)
                .distinct()
                .collect(Collectors.toList());
    }
}
