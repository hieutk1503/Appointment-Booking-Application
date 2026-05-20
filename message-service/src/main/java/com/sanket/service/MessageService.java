package com.sanket.service;

import com.sanket.client.DoctorServiceClient;
import com.sanket.client.PatientServiceClient;
import com.sanket.dto.DoctorDTO;
import com.sanket.dto.PatientDTO;
import com.sanket.entity.Message;
import com.sanket.repository.MessageRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class MessageService {

    @Inject MessageRepository messageRepository;
    @Inject @RestClient PatientServiceClient patientServiceClient;
    @Inject @RestClient DoctorServiceClient doctorServiceClient;

    @Transactional
    public Message sendFromPatientToDoctor(Integer patientId, Integer doctorId, String content) {
        // Verify both exist
        patientServiceClient.getPatientById(patientId);
        doctorServiceClient.getDoctorById(doctorId);

        Message msg = new Message();
        msg.setMessageContent(content);
        msg.setSender(patientId);
        msg.setReceiver(doctorId);
        msg.setPatientId(patientId);
        msg.setDoctorId(doctorId);
        msg.setSenderType("patient");
        msg.setMessageTimeAndDate(LocalDateTime.now());
        messageRepository.persist(msg);
        return msg;
    }

    @Transactional
    public Message sendFromDoctorToPatient(Integer doctorId, Integer patientId, String content) {
        doctorServiceClient.getDoctorById(doctorId);
        patientServiceClient.getPatientById(patientId);

        Message msg = new Message();
        msg.setMessageContent(content);
        msg.setSender(doctorId);
        msg.setReceiver(patientId);
        msg.setPatientId(patientId);
        msg.setDoctorId(doctorId);
        msg.setSenderType("doctor");
        msg.setMessageTimeAndDate(LocalDateTime.now());
        messageRepository.persist(msg);
        return msg;
    }

    public List<Message> getConversation(Integer patientId, Integer doctorId) {
        return messageRepository.findByPatientIdAndDoctorId(patientId, doctorId);
    }

    public List<Map<String, Object>> getDoctorContacts(Integer doctorId) {
        List<Integer> patientIds = messageRepository.findDistinctPatientIdsByDoctorId(doctorId);
        List<Map<String, Object>> contacts = new ArrayList<>();
        for (Integer pid : patientIds) {
            try {
                PatientDTO patient = patientServiceClient.getPatientById(pid);
                contacts.add(Map.of(
                    "id", pid,
                    "name", patient.getName() != null ? patient.getName() : "Patient #" + pid,
                    "type", "patient"
                ));
            } catch (Exception e) {
                contacts.add(Map.of("id", pid, "name", "Patient #" + pid, "type", "patient"));
            }
        }
        return contacts;
    }

    public List<Map<String, Object>> getPatientContacts(Integer patientId) {
        List<Integer> doctorIds = messageRepository.findDistinctDoctorIdsByPatientId(patientId);
        List<Map<String, Object>> contacts = new ArrayList<>();
        for (Integer did : doctorIds) {
            try {
                DoctorDTO doctor = doctorServiceClient.getDoctorById(did);
                contacts.add(Map.of(
                    "id", did,
                    "name", doctor.getName() != null ? doctor.getName() : "Doctor #" + did,
                    "type", "doctor"
                ));
            } catch (Exception e) {
                contacts.add(Map.of("id", did, "name", "Doctor #" + did, "type", "doctor"));
            }
        }
        return contacts;
    }
}
