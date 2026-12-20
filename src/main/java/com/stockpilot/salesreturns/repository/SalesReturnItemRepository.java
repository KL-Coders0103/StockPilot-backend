package com.stockpilot.salesreturns.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockpilot.salesreturns.entity.SalesReturnItem;

public interface SalesReturnItemRepository extends JpaRepository<SalesReturnItem, UUID> {
    List<SalesReturnItem> findBySalesReturnId(UUID salesReturnId);
}