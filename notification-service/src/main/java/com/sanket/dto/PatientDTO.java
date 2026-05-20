package com.sanket.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PatientDTO {
    private Integer patientId;
    private String name;
    private String mobileNo;
    private String email;
    private String type;
}
