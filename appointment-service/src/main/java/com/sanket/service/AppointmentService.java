package com.sanket.service;

import com.sanket.client.DoctorServiceClient;
import com.sanket.client.PatientServiceClient;
import com.sanket.dto.BlockedSlotDTO;
import com.sanket.dto.DoctorDTO;
import com.sanket.dto.NotificationEvent;
import com.sanket.dto.PatientDTO;
import com.sanket.entity.Appointment;
import com.sanket.exception.AppointmentException;
import com.sanket.repository.AppointmentRepository;
import io.smallrye.reactive.messaging.MutinyEmitter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class AppointmentService {

    @Inject
    AppointmentRepository appointmentRepository;

    @Inject
    @RestClient
    PatientServiceClient patientServiceClient;

    @Inject
    @RestClient
    DoctorServiceClient doctorServiceClient;

    @Inject
    @Channel("notification-events")
    MutinyEmitter<NotificationEvent> notificationEmitter;

    @Transactional
    public Appointment bookAppointment(Integer patientId, Integer doctorId, LocalDateTime dateTime, String symptoms)
            throws AppointmentException {

        // Fetch patient and doctor from their respective services
        PatientDTO patient = patientServiceClient.getPatientById(patientId);
        if (patient == null) throw new AppointmentException("Patient not found with id " + patientId);

        DoctorDTO doctor = doctorServiceClient.getDoctorById(doctorId);
        if (doctor == null) throw new AppointmentException("Doctor not found with id " + doctorId);

        // Check doctor status
        if ("ON_LEAVE".equals(doctor.getStatus())) {
            throw new AppointmentException("Doctor is currently on leave and not accepting appointments.");
        }

        // Check valid time slot
        List<LocalDateTime> available = getAvailableSlots(doctor);
        boolean validSlot = available.stream().anyMatch(dt -> dt.isEqual(dateTime));
        if (!validSlot) throw new AppointmentException("Invalid appointment time: " + dateTime);

        // Check not already booked
        List<Appointment> existing = appointmentRepository.findByDoctorId(doctorId);
        boolean alreadyBooked = existing.stream()
                .anyMatch(a -> a.getAppointmentDateAndTime().isEqual(dateTime)
                        && !"CANCELLED".equals(a.getStatus()));
        if (alreadyBooked)
            throw new AppointmentException("This time is already booked: " + dateTime);

        // Create appointment
        Appointment appointment = new Appointment();
        appointment.setPatientId(patientId);
        appointment.setDoctorId(doctorId);
        appointment.setAppointmentDateAndTime(dateTime);
        appointment.setSymptoms(symptoms);
        appointment.setStatus("UPCOMING");
        appointmentRepository.persist(appointment);

        // Publish notification event via RabbitMQ
        NotificationEvent event = new NotificationEvent();
        event.setToEmail(patient.getEmail());
        event.setSubject("Appointment Booked at " + dateTime);
        event.setBody("Dear " + patient.getName() + ",\nYou have booked an appointment with Dr. "
                + doctor.getName() + " (" + doctor.getSpecialty() + ")"
                + "\nAppointment ID: " + appointment.getAppointmentId()
                + "\nDate/Time: " + dateTime
                + (symptoms != null ? "\nSymptoms: " + symptoms : "")
                + "\n\nThanks,\nAppointment Booking Application");
        event.setType("APPOINTMENT_BOOKED");
        notificationEmitter.send(event).subscribe().with(
                success -> {},
                failure -> System.err.println("Failed to send notification: " + failure.getMessage())
        );

        return appointment;
    }

    public List<Appointment> getPatientAppointments(Integer patientId) throws AppointmentException {
        return appointmentRepository.findByPatientId(patientId);
    }

    public List<Appointment> getDoctorAppointments(Integer doctorId) throws AppointmentException {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    public List<Appointment> getUpcomingAppointments(Integer doctorId) throws AppointmentException {
        return appointmentRepository.findByDoctorId(doctorId).stream()
                .filter(a -> "UPCOMING".equals(a.getStatus()))
                .collect(Collectors.toList());
    }

    public List<Appointment> getPastAppointments(Integer doctorId) throws AppointmentException {
        return appointmentRepository.findByDoctorId(doctorId).stream()
                .filter(a -> !"UPCOMING".equals(a.getStatus()))
                .collect(Collectors.toList());
    }

    @Transactional
    public Appointment cancelAppointment(Integer appointmentId, Integer patientId)
            throws AppointmentException {

        Appointment appointment = appointmentRepository.findById(Long.valueOf(appointmentId));
        if (appointment == null) throw new AppointmentException("Appointment not found: " + appointmentId);

        if (!"UPCOMING".equals(appointment.getStatus())) {
            throw new AppointmentException("Only UPCOMING appointments can be cancelled.");
        }

        // Must cancel at least 2 hours before
        if (LocalDateTime.now().plusHours(2).isAfter(appointment.getAppointmentDateAndTime())) {
            throw new AppointmentException("Cannot cancel less than 2 hours before the appointment.");
        }

        appointment.setStatus("CANCELLED");
        appointmentRepository.persist(appointment);

        // Publish cancellation notification
        try {
            PatientDTO patient = patientServiceClient.getPatientById(patientId);
            NotificationEvent event = new NotificationEvent();
            event.setToEmail(patient.getEmail());
            event.setSubject("Appointment Cancelled: " + appointment.getAppointmentDateAndTime());
            event.setBody("Dear " + patient.getName()
                    + ",\nYour appointment (ID: " + appointmentId + ") has been cancelled."
                    + "\n\nThanks,\nAppointment Booking Application");
            event.setType("APPOINTMENT_CANCELLED");
            notificationEmitter.send(event).subscribe().with(s -> {}, f -> {});
        } catch (Exception ignored) {}

        return appointment;
    }

    @Transactional
    public Appointment doctorCancelAppointment(Integer appointmentId, Integer doctorId)
            throws AppointmentException {

        Appointment appointment = appointmentRepository.findById(Long.valueOf(appointmentId));
        if (appointment == null) throw new AppointmentException("Appointment not found: " + appointmentId);
        if (!appointment.getDoctorId().equals(doctorId))
            throw new AppointmentException("This appointment does not belong to you.");

        if (!"UPCOMING".equals(appointment.getStatus())) {
            throw new AppointmentException("Only UPCOMING appointments can be cancelled.");
        }

        appointment.setStatus("CANCELLED");
        appointmentRepository.persist(appointment);

        // Notify patient about doctor cancellation
        try {
            PatientDTO patient = patientServiceClient.getPatientById(appointment.getPatientId());
            DoctorDTO doctor = doctorServiceClient.getDoctorById(doctorId);
            NotificationEvent event = new NotificationEvent();
            event.setToEmail(patient.getEmail());
            event.setSubject("Appointment Cancelled by Doctor: " + appointment.getAppointmentDateAndTime());
            event.setBody("Dear " + patient.getName()
                    + ",\nYour appointment (ID: " + appointmentId + ") with Dr. " + doctor.getName()
                    + " has been cancelled by the doctor."
                    + "\nPlease book another appointment."
                    + "\n\nThanks,\nAppointment Booking Application");
            event.setType("APPOINTMENT_CANCELLED");
            notificationEmitter.send(event).subscribe().with(s -> {}, f -> {});
        } catch (Exception ignored) {}

        return appointment;
    }

    @Transactional
    public Appointment updateAppointmentStatus(Integer appointmentId, Integer doctorId, String newStatus)
            throws AppointmentException {

        Appointment appointment = appointmentRepository.findById(Long.valueOf(appointmentId));
        if (appointment == null) throw new AppointmentException("Appointment not found: " + appointmentId);
        if (!appointment.getDoctorId().equals(doctorId))
            throw new AppointmentException("This appointment does not belong to you.");

        // Valid transitions: UPCOMING -> COMPLETED, UPCOMING -> NO_SHOW
        if (!"UPCOMING".equals(appointment.getStatus())) {
            throw new AppointmentException("Can only update UPCOMING appointments.");
        }
        if (!"COMPLETED".equals(newStatus) && !"NO_SHOW".equals(newStatus)) {
            throw new AppointmentException("Invalid status. Use COMPLETED or NO_SHOW.");
        }

        appointment.setStatus(newStatus);
        appointmentRepository.persist(appointment);
        return appointment;
    }

    public List<DoctorDTO> getDoctorsBySpecialty(String specialty) {
        return doctorServiceClient.getDoctorsBySpecialty(specialty);
    }

    public List<LocalDateTime> getAvailableSlots(DoctorDTO doctor) {
        List<LocalDateTime> slots = new ArrayList<>();
        Integer from = doctor.getAppointmentFromTime();
        Integer to = doctor.getAppointmentToTime();
        if (from == null || to == null) return slots;

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        // Today and tomorrow slots
        for (int day = 0; day <= 1; day++) {
            LocalDateTime base = now.plusDays(day);
            for (int hour = from; hour <= to; hour++) {
                String timeStr = base.toLocalDate() + " " + String.format("%02d", hour) + ":00";
                LocalDateTime slot = LocalDateTime.parse(timeStr, fmt);
                if (slot.isAfter(now)) slots.add(slot);
            }
        }

        // Remove already booked slots (only UPCOMING ones)
        List<Appointment> booked = appointmentRepository.findByDoctorId(doctor.getDoctorId());
        Set<LocalDateTime> bookedTimes = booked.stream()
                .filter(a -> "UPCOMING".equals(a.getStatus()))
                .map(Appointment::getAppointmentDateAndTime)
                .collect(Collectors.toSet());
        slots.removeIf(bookedTimes::contains);

        // Remove blocked slots from doctor-service
        try {
            List<BlockedSlotDTO> blockedSlots = doctorServiceClient.getBlockedSlots(doctor.getDoctorId());
            if (blockedSlots != null && !blockedSlots.isEmpty()) {
                Set<LocalDateTime> blockedTimes = blockedSlots.stream()
                        .map(BlockedSlotDTO::getBlockedDateTime)
                        .collect(Collectors.toSet());
                slots.removeIf(blockedTimes::contains);
            }
        } catch (Exception e) {
            // If blocked slots fetch fails, continue without filtering
            System.err.println("Could not fetch blocked slots: " + e.getMessage());
        }

        return slots;
    }

    public List<LocalDateTime> getAvailableTimingForDoctor(Integer doctorId) throws AppointmentException {
        DoctorDTO doctor = doctorServiceClient.getDoctorById(doctorId);
        if (doctor == null) throw new AppointmentException("Doctor not found: " + doctorId);
        return getAvailableSlots(doctor);
    }

    public List<Appointment> getUpcomingTomorrow() {
        LocalDateTime tomorrowStart = LocalDateTime.now().plusDays(1).toLocalDate().atStartOfDay();
        LocalDateTime tomorrowEnd = tomorrowStart.plusDays(1);
        return appointmentRepository.list(
                "status = ?1 AND appointmentDateAndTime >= ?2 AND appointmentDateAndTime < ?3",
                "UPCOMING", tomorrowStart, tomorrowEnd
        );
    }

    public List<DoctorDTO> searchDoctorsByName(String name) {
        return doctorServiceClient.searchDoctorsByName(name);
    }
}
