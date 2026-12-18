package com.stockpilot.inventory.repository;

import com.stockpilot.inventory.entity.StockMovement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface StockMovementRepository
        extends JpaRepository<StockMovement, UUID> {

    Page<StockMovement>
        findByBusinessIdAndBranchIdOrderByCreatedAtDescIdDesc(
                UUID businessId,
                UUID branchId,
                Pageable pageable
        );

    Page<StockMovement>
        findByBusinessIdAndBranchIdAndProductIdOrderByCreatedAtDescIdDesc(
                UUID businessId,
                UUID branchId,
                UUID productId,
                Pageable pageable
        );
}