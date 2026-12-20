package com.stockpilot.purchase.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockpilot.purchase.entity.SupplierInvoice;

public interface SupplierInvoiceRepository extends JpaRepository<SupplierInvoice, UUID> {
    List<SupplierInvoice> findByPurchaseOrderId(UUID purchaseOrderId);
    boolean existsByBusinessIdAndSupplierIdAndInvoiceNumber(UUID businessId, UUID supplierId, String invoiceNumber);
}