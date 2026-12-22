package com.stockpilot.stockcount.repository;

import com.stockpilot.stockcount.entity.StockCountItem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StockCountItemRepository
        extends JpaRepository<StockCountItem, UUID> {

    List<StockCountItem>
        findByCountIdAndBusinessIdAndBranchId(
                UUID countId,
                UUID businessId,
                UUID branchId
        );
}