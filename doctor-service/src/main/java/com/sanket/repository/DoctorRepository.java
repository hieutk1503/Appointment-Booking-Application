package com.sanket.repository;

import com.sanket.entity.Doctor;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class DoctorRepository implements PanacheRepository<Doctor> {

    public Doctor findByMobileNo(String mobileNo) {
        return find("mobileNo", mobileNo).firstResult();
    }

    public List<Doctor> findAllValid() {
        return list("validDoctor", true);
    }

    public List<Doctor> findByNameContaining(String name) {
        return list("LOWER(name) LIKE ?1 AND validDoctor = true",
                "%" + name.toLowerCase() + "%");
    }
}
