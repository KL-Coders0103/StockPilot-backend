package com.stockpilot.customer.repository;

import com.stockpilot.customer.entity.Customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository
        extends JpaRepository<Customer, UUID> {

    Optional<Customer> findByIdAndBusinessId(
            UUID id,
            UUID businessId
    );

    Page<Customer> findByBusinessId(
            UUID businessId,
            Pageable pageable
    );

    @Query("""
        SELECT c FROM Customer c
        WHERE c.businessId = :businessId
        AND (
            LOCATE(LOWER(:q), LOWER(c.name)) > 0
            OR LOCATE(:q, COALESCE(c.phone, '')) > 0
        )
        """)
    Page<Customer> search(
            @Param("businessId") UUID businessId,
            @Param("q") String query,
            Pageable pageable
    );
}