package com.sanket.service;

import com.sanket.dto.LoginDTO;
import com.sanket.dto.LoginResponse;
import com.sanket.entity.Patient;
import com.sanket.exception.LoginException;
import com.sanket.repository.PatientRepository;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Duration;
import java.util.Set;

@ApplicationScoped
public class AuthService {

    @Inject
    PatientRepository patientRepository;

    @Transactional
    public LoginResponse login(LoginDTO loginDTO) throws LoginException {

        String mobileNo = normalizeMobileNo(loginDTO.getMobileNo());
        Patient patient = patientRepository.findByMobileNo(mobileNo);

        if (patient == null) {
            throw new LoginException("Please enter valid mobile number " + mobileNo);
        }

        if (!passwordMatches(loginDTO.getPassword(), patient)) {
            throw new LoginException("Please enter valid password");
        }

        // Determine role: admin if password is "admin" and mobile is "1234567890"
        String role;
        if (BcryptUtil.matches("admin", patient.getPassword())
                && "1234567890".equals(patient.getMobileNo())) {
            role = "admin";
            patient.setType("admin");
        } else {
            role = "patient";
            patient.setType("patient");
        }

        patientRepository.persist(patient);

        // Generate JWT token
        String token = Jwt.issuer("https://appointment-booking.com")
                .upn(patient.getMobileNo())
                .subject(String.valueOf(patient.getPatientId()))
                .groups(Set.of(role))
                .claim("name", patient.getName() != null ? patient.getName() : "")
                .claim("email", patient.getEmail() != null ? patient.getEmail() : "")
                .claim("userType", role)
                .claim("userId", patient.getPatientId())
                .expiresIn(Duration.ofHours(24))
                .sign();

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setType(role);
        response.setMsg("Login Successful as " + role);

        return response;
    }

    private String normalizeMobileNo(String mobileNo) {
        return mobileNo == null ? "" : mobileNo.replaceAll("\\D", "");
    }

    private boolean passwordMatches(String rawPassword, Patient patient) {
        if (rawPassword == null || patient.getPassword() == null) {
            return false;
        }

        String storedPassword = patient.getPassword();
        if (storedPassword.startsWith("$2")) {
            return BcryptUtil.matches(rawPassword, storedPassword);
        }

        if (storedPassword.equals(rawPassword)) {
            patient.setPassword(BcryptUtil.bcryptHash(rawPassword));
            return true;
        }

        return false;
    }
}
