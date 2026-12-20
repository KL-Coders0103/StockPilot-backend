package com.stockpilot.salesreturns.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.stockpilot.salesreturns.entity.SalesReturn;

public interface SalesReturnRepository extends JpaRepository<SalesReturn, UUID> {
    Page<SalesReturn> findByBusinessId(UUID businessId, Pageable pageable);
    Optional<SalesReturn> findByIdAndBusinessId(UUID id, UUID businessId);
    boolean existsByBusinessIdAndReturnNumber(UUID businessId, String returnNumber);
}