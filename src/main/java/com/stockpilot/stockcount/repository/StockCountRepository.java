package com.stockpilot.stockcount.repository;

import com.stockpilot.stockcount.entity.StockCount;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockCountRepository
        extends JpaRepository<StockCount, UUID> {

    List<StockCount>
        findByBusinessIdAndBranchIdOrderByCreatedAtDesc(
                UUID businessId,
                UUID branchId
        );

    Optional<StockCount>
        findByIdAndBusinessIdAndBranchId(
                UUID id,
                UUID businessId,
                UUID branchId
        );
}