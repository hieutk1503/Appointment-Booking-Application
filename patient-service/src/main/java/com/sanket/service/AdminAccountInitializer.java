package com.sanket.service;

import com.sanket.entity.Patient;
import com.sanket.repository.PatientRepository;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class AdminAccountInitializer {

    private static final String ADMIN_MOBILE_NO = "1234567890";
    private static final String ADMIN_PASSWORD = "admin";

    @Inject
    PatientRepository patientRepository;

    @Transactional
    void onStart(@Observes StartupEvent event) {
        Patient admin = patientRepository.findByMobileNo(ADMIN_MOBILE_NO);

        if (admin == null) {
            admin = new Patient();
            admin.setName("Admin");
            admin.setMobileNo(ADMIN_MOBILE_NO);
            admin.setEmail("admin@medbook.local");
            admin.setPassword(BcryptUtil.bcryptHash(ADMIN_PASSWORD));
            admin.setType("admin");
            patientRepository.persist(admin);
            return;
        }

        admin.setType("admin");
        if (admin.getName() == null || admin.getName().isBlank()) {
            admin.setName("Admin");
        }
        if (admin.getEmail() == null || admin.getEmail().isBlank()) {
            admin.setEmail("admin@medbook.local");
        }
        if (!passwordIsAdmin(admin.getPassword())) {
            admin.setPassword(BcryptUtil.bcryptHash(ADMIN_PASSWORD));
        }

        patientRepository.persist(admin);
    }

    private boolean passwordIsAdmin(String storedPassword) {
        if (storedPassword == null || storedPassword.isBlank()) {
            return false;
        }
        if (storedPassword.startsWith("$2")) {
            return BcryptUtil.matches(ADMIN_PASSWORD, storedPassword);
        }
        return ADMIN_PASSWORD.equals(storedPassword);
    }
}
