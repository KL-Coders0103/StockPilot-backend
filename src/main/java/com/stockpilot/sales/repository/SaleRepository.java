package com.stockpilot.sales.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.stockpilot.sales.entity.Sale;

public interface SaleRepository extends JpaRepository<Sale, UUID> {
    Page<Sale> findByBusinessId(UUID businessId, Pageable pageable);
    Optional<Sale> findByIdAndBusinessId(UUID id, UUID businessId);
    boolean existsByBusinessIdAndInvoiceNumber(UUID businessId, String invoiceNumber);
    Page<Sale> findByBusinessIdAndBranchId(UUID businessId, UUID branchId, Pageable pageable);
}
