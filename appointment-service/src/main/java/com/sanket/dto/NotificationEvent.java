package com.sanket.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
public class NotificationEvent {
    private String toEmail;
    private String subject;
    private String body;
    private String type;  // "APPOINTMENT_BOOKED", "APPOINTMENT_CANCELLED"
}
