package com.sanket.service;

import com.sanket.dto.LoginDTO;
import com.sanket.dto.LoginResponse;
import com.sanket.entity.Doctor;
import com.sanket.exception.LoginException;
import com.sanket.repository.DoctorRepository;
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
    DoctorRepository doctorRepository;

    @Transactional
    public LoginResponse login(LoginDTO loginDTO) throws LoginException {

        String mobileNo = normalizeMobileNo(loginDTO.getMobileNo());
        Doctor doctor = doctorRepository.findByMobileNo(mobileNo);
        if (doctor == null) throw new LoginException("Please enter valid mobile number " + mobileNo);

        if (!passwordMatches(loginDTO.getPassword(), doctor)) {
            throw new LoginException("Please enter valid password");
        }

        if (Boolean.FALSE.equals(doctor.getValidDoctor())) {
            throw new LoginException("You don't have permission to login. Please contact Admin.");
        }

        doctor.setType("doctor");
        doctorRepository.persist(doctor);

        String token = Jwt.issuer("https://appointment-booking.com")
                .upn(doctor.getMobileNo())
                .subject(String.valueOf(doctor.getDoctorId()))
                .groups(Set.of("doctor"))
                .claim("name", doctor.getName() != null ? doctor.getName() : "")
                .claim("userType", "doctor")
                .claim("userId", doctor.getDoctorId())
                .expiresIn(Duration.ofHours(24))
                .sign();

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setType("doctor");
        response.setMsg("Login Successful as doctor");
        return response;
    }

    private String normalizeMobileNo(String mobileNo) {
        return mobileNo == null ? "" : mobileNo.replaceAll("\\D", "");
    }

    private boolean passwordMatches(String rawPassword, Doctor doctor) {
        if (rawPassword == null || doctor.getPassword() == null) {
            return false;
        }

        String storedPassword = doctor.getPassword();
        if (storedPassword.startsWith("$2")) {
            return BcryptUtil.matches(rawPassword, storedPassword);
        }

        if (storedPassword.equals(rawPassword)) {
            doctor.setPassword(BcryptUtil.bcryptHash(rawPassword));
            return true;
        }

        return false;
    }
}
