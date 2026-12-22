package com.stockpilot.sales.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.stockpilot.sales.entity.Sale;

public interface SaleRepository
        extends JpaRepository<Sale, UUID> {

    Page<Sale> findByBusinessId(
            UUID businessId,
            Pageable pageable
    );

    Optional<Sale> findByIdAndBusinessId(
            UUID id,
            UUID businessId
    );

    boolean existsByBusinessIdAndInvoiceNumber(
            UUID businessId,
            String invoiceNumber
    );

    Page<Sale> findByBusinessIdAndBranchId(
            UUID businessId,
            UUID branchId,
            Pageable pageable
    );

    @Query("""
        SELECT s FROM Sale s
        WHERE s.businessId = :businessId
        AND s.customerId = :customerId
        AND s.status = 'COMPLETED'
        AND (
            :owner = true
            OR EXISTS (
                SELECT e.id FROM EmployeeBranch e
                WHERE e.businessId = :businessId
                AND e.memberId = :memberId
                AND e.branchId = s.branchId
            )
        )
        AND (
            :cashier = false
            OR s.createdBy = :userId
        )
        """)
    Page<Sale> findCustomerHistory(

            @Param("businessId") UUID businessId,

            @Param("customerId") UUID customerId,

            @Param("memberId") UUID memberId,

            @Param("userId") UUID userId,

            @Param("owner") boolean owner,

            @Param("cashier") boolean cashier,

            Pageable pageable
    );
}