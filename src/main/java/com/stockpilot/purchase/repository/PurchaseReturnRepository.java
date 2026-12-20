package com.stockpilot.purchase.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.stockpilot.purchase.entity.PurchaseReturn;

public interface PurchaseReturnRepository extends JpaRepository<PurchaseReturn, UUID> {
    Page<PurchaseReturn> findByBusinessId(UUID businessId, Pageable pageable);
    Optional<PurchaseReturn> findByIdAndBusinessId(UUID id, UUID businessId);
}
