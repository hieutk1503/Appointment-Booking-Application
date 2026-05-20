package com.sanket.service;

import com.sanket.dto.ForgetPasswordDTO;
import com.sanket.dto.PatientDTO;
import com.sanket.entity.Patient;
import com.sanket.exception.PasswordException;
import com.sanket.exception.PatientException;
import com.sanket.repository.PatientRepository;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class PatientService {

    @Inject
    PatientRepository patientRepository;

    @Transactional
    public Patient createPatient(Patient patient) throws PatientException {

        patient.setMobileNo(normalizeMobileNo(patient.getMobileNo()));
        Patient existing = patientRepository.findByMobileNo(patient.getMobileNo());

        if (existing != null) {
            throw new PatientException(
                    "Patient already registered with this mobile no " + patient.getMobileNo());
        }

        patient.setType("patient");
        patient.setPassword(BcryptUtil.bcryptHash(patient.getPassword()));
        patientRepository.persist(patient);

        return patient;
    }

    @Transactional
    public Patient updatePatient(Patient patient, Integer authenticatedPatientId) throws PatientException {

        Patient existing = patientRepository.findById(Long.valueOf(authenticatedPatientId));

        if (existing == null) {
            throw new PatientException("Patient not found");
        }

        if (patient.getName() != null) existing.setName(patient.getName().trim());
        if (patient.getMobileNo() != null) existing.setMobileNo(normalizeMobileNo(patient.getMobileNo()));
        if (patient.getEmail() != null) existing.setEmail(patient.getEmail().trim());
        if (patient.getDateOfBirth() != null) existing.setDateOfBirth(patient.getDateOfBirth());
        if (patient.getGender() != null) existing.setGender(patient.getGender().trim());
        if (patient.getAddress() != null) existing.setAddress(patient.getAddress().trim());
        if (patient.getMedicalHistory() != null) existing.setMedicalHistory(patient.getMedicalHistory().trim());

        patientRepository.persist(existing);
        return existing;
    }

    public Patient getPatientDetails(Integer patientId) throws PatientException {

        Patient patient = patientRepository.findById(Long.valueOf(patientId));

        if (patient == null) {
            throw new PatientException("Patient not found.");
        }

        return patient;
    }

    public PatientDTO toDTO(Patient patient) {
        return new PatientDTO(
                patient.getPatientId(),
                patient.getName(),
                patient.getMobileNo(),
                patient.getEmail(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getAddress(),
                patient.getMedicalHistory(),
                patient.getType()
        );
    }

    public java.util.List<PatientDTO> getAllPatients() {
        return patientRepository.listAll().stream()
                .map(this::toDTO)
                .collect(java.util.stream.Collectors.toList());
    }

    @Transactional
    public Patient forgetPassword(Integer patientId, ForgetPasswordDTO dto) throws PasswordException {

        Patient patient = patientRepository.findById(Long.valueOf(patientId));

        if (patient == null) {
            throw new PasswordException("Patient not found.");
        }

        if (!BcryptUtil.matches(dto.getOldPassword(), patient.getPassword())) {
            throw new PasswordException("Please enter valid old password.");
        }

        if (dto.getOldPassword().equals(dto.getNewPassword())) {
            throw new PasswordException("Please enter new password.");
        }

        if (!dto.getNewPassword().equals(dto.getConfirmNewPassword())) {
            throw new PasswordException("Please match both password. New password and confirm new password");
        }

        patient.setPassword(BcryptUtil.bcryptHash(dto.getNewPassword()));
        patientRepository.persist(patient);

        return patient;
    }

    private String normalizeMobileNo(String mobileNo) {
        return mobileNo == null ? "" : mobileNo.replaceAll("\\D", "");
    }
}
