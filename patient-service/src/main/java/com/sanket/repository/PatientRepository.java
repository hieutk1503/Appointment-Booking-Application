package com.sanket.repository;

import com.sanket.entity.Patient;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PatientRepository implements PanacheRepository<Patient> {

    public Patient findByMobileNo(String mobileNo) {
        return find("mobileNo", mobileNo).firstResult();
    }
}
