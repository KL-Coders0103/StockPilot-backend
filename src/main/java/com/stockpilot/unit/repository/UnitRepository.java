package com.stockpilot.unit.repository;

import com.stockpilot.unit.entity.Unit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UnitRepository extends JpaRepository<Unit, UUID> {
    List<Unit> findByBusinessId(UUID businessId);
    Optional<Unit> findByIdAndBusinessId(UUID id, UUID businessId);
    boolean existsByBusinessIdAndName(UUID businessId, String name);
}