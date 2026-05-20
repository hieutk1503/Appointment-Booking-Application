package com.sanket.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
public class Appointment extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer appointmentId;

    // References to other services (stored as IDs, not JPA relationships)
    private Integer patientId;
    private Integer doctorId;

    private LocalDateTime appointmentDateAndTime;

    @Column(columnDefinition = "TEXT")
    private String symptoms;

    // UPCOMING, COMPLETED, CANCELLED, NO_SHOW
    private String status = "UPCOMING";
}
