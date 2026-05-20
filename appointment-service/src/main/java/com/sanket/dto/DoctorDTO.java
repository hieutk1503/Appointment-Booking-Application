package com.sanket.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DoctorDTO {
    private Integer doctorId;
    private String mobileNo;
    private String name;
    private String specialty;
    private String location;
    private Boolean insuranceAcceptance;
    private String education;
    private String experience;
    private Integer appointmentFromTime;
    private Integer appointmentToTime;
    private Double consultationFee;
    private String status;
    private String doctorImg;
    private Boolean validDoctor;
}
