package com.sanket.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DoctorDTO {
    private Integer doctorId;
    private String mobileNo;
    private String name;
    private String specialty;
}
