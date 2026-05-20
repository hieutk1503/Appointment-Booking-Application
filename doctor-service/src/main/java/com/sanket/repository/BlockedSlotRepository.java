package com.sanket.repository;

import com.sanket.entity.BlockedSlot;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class BlockedSlotRepository implements PanacheRepository<BlockedSlot> {

    public List<BlockedSlot> findByDoctorId(Integer doctorId) {
        return list("doctorId", doctorId);
    }
}
