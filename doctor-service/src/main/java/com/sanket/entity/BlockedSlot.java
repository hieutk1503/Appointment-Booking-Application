package com.sanket.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "blocked_slots")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
public class BlockedSlot extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer blockedSlotId;

    private Integer doctorId;
    private LocalDateTime blockedDateTime;
    private String reason;
}
