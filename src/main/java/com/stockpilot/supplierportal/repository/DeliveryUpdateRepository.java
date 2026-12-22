package com.stockpilot.supplierportal.repository;

import com.stockpilot.supplierportal.entity.DeliveryUpdate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DeliveryUpdateRepository extends JpaRepository<DeliveryUpdate, UUID> {
	List<DeliveryUpdate> findByPurchaseOrderIdOrderByCreatedAtDesc(UUID purchaseOrderId);
}