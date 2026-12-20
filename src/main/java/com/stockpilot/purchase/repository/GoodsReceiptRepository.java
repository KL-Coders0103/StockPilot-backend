package com.stockpilot.purchase.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockpilot.purchase.entity.GoodsReceipt;

public interface GoodsReceiptRepository extends JpaRepository<GoodsReceipt, UUID> {
    List<GoodsReceipt> findByPurchaseOrderId(UUID purchaseOrderId);
    Optional<GoodsReceipt> findByIdAndBusinessId(UUID id, UUID businessId);
}
