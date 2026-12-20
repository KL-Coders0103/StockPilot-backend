package com.stockpilot.purchase.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockpilot.purchase.entity.PurchaseReturnItem;

public interface PurchaseReturnItemRepository extends JpaRepository<PurchaseReturnItem, UUID> {
    List<PurchaseReturnItem> findByPurchaseReturnId(UUID purchaseReturnId);
}
