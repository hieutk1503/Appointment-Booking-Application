package com.sanket.service;

import com.sanket.client.AppointmentServiceClient;
import com.sanket.client.PatientServiceClient;
import com.sanket.dto.AppointmentDTO;
import com.sanket.dto.PatientDTO;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;
import java.util.List;

/**
 * Cron Job: Mỗi ngày 8h sáng, quét appointments ngày mai
 * và gửi email nhắc nhở cho bệnh nhân.
 */
@ApplicationScoped
public class ReminderScheduler {

    private static final Logger LOG = Logger.getLogger(ReminderScheduler.class);

    @Inject
    Mailer mailer;

    @Inject
    @RestClient
    AppointmentServiceClient appointmentServiceClient;

    @Inject
    @RestClient
    PatientServiceClient patientServiceClient;

    @Scheduled(cron = "0 0 8 * * ?") // Every day at 08:00 AM
    public void sendDailyReminders() {
        LOG.info("===== Daily Reminder Cron Job Started =====");

        try {
            List<AppointmentDTO> tomorrowAppointments = appointmentServiceClient.getUpcomingTomorrowAppointments();

            LOG.infof("Found %d appointments for tomorrow", tomorrowAppointments.size());

            for (AppointmentDTO appt : tomorrowAppointments) {
                try {
                    PatientDTO patient = patientServiceClient.getPatientById(appt.getPatientId());

                    if (patient == null || patient.getEmail() == null || patient.getEmail().isBlank()) {
                        LOG.warnf("No email for patient %d, skipping reminder", appt.getPatientId());
                        continue;
                    }

                    String subject = "Nhac lich kham - Ngay mai " + appt.getAppointmentDateAndTime().toLocalDate();
                    String body = "Xin chao " + patient.getName() + ",\n\n"
                            + "Ban co lich kham vao ngay mai:\n"
                            + "- Thoi gian: " + appt.getAppointmentDateAndTime() + "\n"
                            + "- Ma cuoc hen: " + appt.getAppointmentId() + "\n"
                            + (appt.getSymptoms() != null ? "- Trieu chung: " + appt.getSymptoms() + "\n" : "")
                            + "\nVui long den dung gio!\n\n"
                            + "Tran trong,\nAppointment Booking Application";

                    mailer.send(Mail.withText(patient.getEmail(), subject, body));
                    LOG.infof("Reminder sent to %s for appointment %d", patient.getEmail(), appt.getAppointmentId());

                } catch (Exception e) {
                    LOG.errorf("Failed to send reminder for appointment %d: %s", appt.getAppointmentId(), e.getMessage());
                }
            }

        } catch (Exception e) {
            LOG.errorf("Daily reminder cron job failed: %s", e.getMessage());
        }

        LOG.info("===== Daily Reminder Cron Job Completed =====");
    }
}
