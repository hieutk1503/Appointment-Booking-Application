package com.sanket.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Entity
@Table(name = "doctors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Doctor extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer doctorId;

    @Pattern(regexp = "^[0-9]{10}$", message = "Please enter valid mobile number")
    @Column(unique = true)
    private String mobileNo;

    private String password;
    private String name;
    private String specialty;
    private String location;
    private Boolean insuranceAcceptance;
    private String education;
    private String experience;

    // 24h format: working hours
    private Integer appointmentFromTime;
    private Integer appointmentToTime;

    private Double consultationFee;

    // ACTIVE, ON_LEAVE
    private String status = "ACTIVE";

    // "doctor"
    private String type;
    private String doctorImg;
    private Boolean validDoctor = true;
}
