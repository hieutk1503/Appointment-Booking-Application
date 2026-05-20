package com.sanket.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "patients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Patient extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer patientId;

    private String name;

    @Pattern(regexp = "^[0-9]{10}$", message = "Please enter valid mobile number")
    @Column(unique = true)
    private String mobileNo;

    private String password;

    @Email(message = "Email should be a valid email")
    private String email;

    private LocalDate dateOfBirth;

    private String gender; // MALE, FEMALE, OTHER

    private String address;

    @Column(columnDefinition = "TEXT")
    private String medicalHistory;

    // "patient" or "admin"
    private String type;
}
