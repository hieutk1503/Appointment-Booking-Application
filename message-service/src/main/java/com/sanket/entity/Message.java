package com.sanket.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Message extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer messageId;
    private String messageContent;
    private Integer sender;
    private Integer receiver;
    private Integer patientId;
    private Integer doctorId;
    private String senderType; // "patient" or "doctor"
    private LocalDateTime messageTimeAndDate;
}
