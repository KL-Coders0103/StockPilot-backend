package com.stockpilot.purchase.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.stockpilot.purchase.entity.PurchaseOrder;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> {
    Page<PurchaseOrder> findByBusinessId(UUID businessId, Pageable pageable);
    Optional<PurchaseOrder> findByIdAndBusinessId(UUID id, UUID businessId);
    boolean existsByBusinessIdAndOrderNumber(UUID businessId, String orderNumber);
    Page<PurchaseOrder> findByBusinessIdAndStatus(UUID businessId, String status, Pageable pageable);
    Page<PurchaseOrder> findByBusinessIdAndSupplierId(UUID businessId, UUID supplierId, Pageable pageable);
}
