package com.stockpilot.damagedstock.repository;

import com.stockpilot.damagedstock.entity.DamagedStock;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DamagedStockRepository
        extends JpaRepository<DamagedStock, UUID> {

    List<DamagedStock>
        findByBusinessIdAndBranchIdOrderByCreatedAtDesc(
                UUID businessId,
                UUID branchId
        );

    Optional<DamagedStock>
        findByIdAndBusinessIdAndBranchId(
                UUID id,
                UUID businessId,
                UUID branchId
        );
}