package com.sanket.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ForgetPasswordDTO {

    private String oldPassword;
    private String newPassword;
    private String confirmNewPassword;
}
