package com.stockpilot.supplier.repository;

import com.stockpilot.supplier.entity.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SupplierRepository extends JpaRepository<Supplier, UUID> {

    Page<Supplier> findByBusinessId(UUID businessId, Pageable pageable);
    Optional<Supplier> findByIdAndBusinessId(UUID id, UUID businessId);
    boolean existsByBusinessIdAndName(UUID businessId, String name);
    @Query("""
        SELECT s FROM Supplier s
        WHERE s.businessId = :businessId
        AND (LOWER(s.name) LIKE LOWER(CONCAT('%', :q, '%'))
             OR LOWER(s.contactPerson) LIKE LOWER(CONCAT('%', :q, '%'))
             OR s.phone = :q)
        """)
    Page<Supplier> search(@Param("businessId") UUID businessId,
                          @Param("q") String q,
                          Pageable pageable);
}