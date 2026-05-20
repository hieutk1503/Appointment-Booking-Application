package com.sanket.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PatientDTO {

    private Integer patientId;
    private String name;
    private String mobileNo;
    private String email;
    private LocalDate dateOfBirth;
    private String gender;
    private String address;
    private String medicalHistory;
    private String type;
}
