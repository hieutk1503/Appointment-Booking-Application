package com.sanket.service;

import com.sanket.dto.BlockedSlotDTO;
import com.sanket.dto.DoctorDTO;
import com.sanket.entity.BlockedSlot;
import com.sanket.entity.Doctor;
import com.sanket.exception.DoctorException;
import com.sanket.repository.BlockedSlotRepository;
import com.sanket.repository.DoctorRepository;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class DoctorService {

    @Inject
    DoctorRepository doctorRepository;

    @Inject
    BlockedSlotRepository blockedSlotRepository;

    public Doctor getDoctorDetails(Integer doctorId) throws DoctorException {
        Doctor doctor = doctorRepository.findById(Long.valueOf(doctorId));
        if (doctor == null) throw new DoctorException("Doctor not found with id " + doctorId);
        return doctor;
    }

    public List<Doctor> getAllDoctors() throws DoctorException {
        return doctorRepository.listAll();
    }

    public List<Doctor> getAllValidDoctors() throws DoctorException {
        return doctorRepository.findAllValid();
    }

    @Transactional
    public Doctor registerDoctor(Doctor doctor) throws DoctorException {
        doctor.setMobileNo(normalizeMobileNo(doctor.getMobileNo()));
        Doctor existing = doctorRepository.findByMobileNo(doctor.getMobileNo());
        if (existing != null) throw new DoctorException("Doctor already registered with mobile no. " + doctor.getMobileNo());
        doctor.setType("doctor");
        doctor.setPassword(BcryptUtil.bcryptHash(doctor.getPassword()));
        doctor.setValidDoctor(true);
        doctorRepository.persist(doctor);
        return doctor;
    }

    @Transactional
    public Doctor revokePermission(Integer doctorId) throws DoctorException {
        Doctor doctor = doctorRepository.findById(Long.valueOf(doctorId));
        if (doctor == null) throw new DoctorException("Doctor not found with id " + doctorId);
        doctor.setValidDoctor(false);
        doctorRepository.persist(doctor);
        return doctor;
    }

    @Transactional
    public Doctor grantPermission(Integer doctorId) throws DoctorException {
        Doctor doctor = doctorRepository.findById(Long.valueOf(doctorId));
        if (doctor == null) throw new DoctorException("Doctor not found with id " + doctorId);
        doctor.setValidDoctor(true);
        doctorRepository.persist(doctor);
        return doctor;
    }

    @Transactional
    public Doctor updateDoctorProfile(Integer doctorId, Doctor update) throws DoctorException {
        Doctor doctor = doctorRepository.findById(Long.valueOf(doctorId));
        if (doctor == null) throw new DoctorException("Doctor not found with id " + doctorId);

        if (update.getName() != null) doctor.setName(update.getName().trim());
        if (update.getSpecialty() != null) doctor.setSpecialty(update.getSpecialty().trim());
        if (update.getLocation() != null) doctor.setLocation(update.getLocation().trim());
        if (update.getEducation() != null) doctor.setEducation(update.getEducation().trim());
        if (update.getExperience() != null) doctor.setExperience(update.getExperience().trim());
        if (update.getConsultationFee() != null) doctor.setConsultationFee(update.getConsultationFee());
        if (update.getStatus() != null) doctor.setStatus(update.getStatus().trim());
        if (update.getInsuranceAcceptance() != null) doctor.setInsuranceAcceptance(update.getInsuranceAcceptance());
        if (update.getAppointmentFromTime() != null) doctor.setAppointmentFromTime(update.getAppointmentFromTime());
        if (update.getAppointmentToTime() != null) doctor.setAppointmentToTime(update.getAppointmentToTime());

        doctorRepository.persist(doctor);
        return doctor;
    }

    @Transactional
    public void changePassword(Integer doctorId, String oldPassword, String newPassword) throws DoctorException {
        Doctor doctor = doctorRepository.findById(Long.valueOf(doctorId));
        if (doctor == null) throw new DoctorException("Doctor not found with id " + doctorId);

        // Verify old password
        String storedPassword = doctor.getPassword();
        boolean oldMatches = false;
        if (storedPassword != null && storedPassword.startsWith("$2")) {
            oldMatches = BcryptUtil.matches(oldPassword, storedPassword);
        } else if (storedPassword != null && storedPassword.equals(oldPassword)) {
            oldMatches = true;
        }
        if (!oldMatches) throw new DoctorException("Mật khẩu cũ không đúng");

        if (newPassword == null || newPassword.length() < 4) {
            throw new DoctorException("Mật khẩu mới phải có ít nhất 4 ký tự");
        }

        doctor.setPassword(BcryptUtil.bcryptHash(newPassword));
        doctorRepository.persist(doctor);
    }

    // ─── Blocked Slots ──────────────────────────────

    @Transactional
    public BlockedSlot blockSlot(Integer doctorId, LocalDateTime dateTime, String reason) throws DoctorException {
        // Verify doctor exists
        getDoctorDetails(doctorId);

        // Check if already blocked
        List<BlockedSlot> existing = blockedSlotRepository.findByDoctorId(doctorId);
        boolean alreadyBlocked = existing.stream()
                .anyMatch(bs -> bs.getBlockedDateTime().isEqual(dateTime));
        if (alreadyBlocked) throw new DoctorException("Khung giờ này đã bị khoá");

        BlockedSlot slot = new BlockedSlot();
        slot.setDoctorId(doctorId);
        slot.setBlockedDateTime(dateTime);
        slot.setReason(reason);
        blockedSlotRepository.persist(slot);
        return slot;
    }

    @Transactional
    public void unblockSlot(Integer doctorId, Integer blockedSlotId) throws DoctorException {
        BlockedSlot slot = blockedSlotRepository.findById(Long.valueOf(blockedSlotId));
        if (slot == null) throw new DoctorException("Blocked slot not found: " + blockedSlotId);
        if (!slot.getDoctorId().equals(doctorId)) throw new DoctorException("This blocked slot does not belong to you");
        blockedSlotRepository.delete(slot);
    }

    public List<BlockedSlotDTO> getBlockedSlots(Integer doctorId) {
        return blockedSlotRepository.findByDoctorId(doctorId).stream()
                .map(bs -> new BlockedSlotDTO(bs.getBlockedSlotId(), bs.getDoctorId(), bs.getBlockedDateTime(), bs.getReason()))
                .collect(Collectors.toList());
    }

    public List<Doctor> findBySpecialty(String specialty) {
        return doctorRepository.list("specialty", specialty);
    }

    public List<Doctor> searchByName(String name) {
        return doctorRepository.findByNameContaining(name);
    }

    public DoctorDTO toDTO(Doctor doctor) {
        return new DoctorDTO(
                doctor.getDoctorId(), doctor.getMobileNo(), doctor.getName(),
                doctor.getSpecialty(), doctor.getLocation(), doctor.getInsuranceAcceptance(),
                doctor.getEducation(), doctor.getExperience(),
                doctor.getAppointmentFromTime(), doctor.getAppointmentToTime(),
                doctor.getConsultationFee(), doctor.getStatus(),
                doctor.getDoctorImg(), doctor.getValidDoctor()
        );
    }

    private String normalizeMobileNo(String mobileNo) {
        return mobileNo == null ? "" : mobileNo.replaceAll("\\D", "");
    }
}
