package com.stockpilot.customer.repository;

import com.stockpilot.customer.entity.Customer;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository
        extends JpaRepository<Customer, UUID> {

    List<Customer>
        findByBusinessIdOrderByCreatedAtDesc(UUID businessId);

    Optional<Customer> findByIdAndBusinessId(
            UUID id,
            UUID businessId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c FROM Customer c
        WHERE c.id = :id
        AND c.businessId = :businessId
        """)
    Optional<Customer> findForUpdate(
            @Param("id") UUID id,
            @Param("businessId") UUID businessId
    );

    @Query("""
        SELECT c FROM Customer c
        WHERE c.businessId = :businessId
        AND (
            LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR c.phone LIKE CONCAT('%', :keyword, '%')
        )
        ORDER BY c.name
        """)
    List<Customer> search(
            @Param("businessId") UUID businessId,
            @Param("keyword") String keyword
    );
}