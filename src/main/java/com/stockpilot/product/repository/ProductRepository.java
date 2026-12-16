package com.stockpilot.product.repository;

import com.stockpilot.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    Page<Product> findByBusinessId(UUID businessId, Pageable pageable);

    Optional<Product> findByIdAndBusinessId(UUID id, UUID businessId);

    boolean existsByBusinessIdAndSku(UUID businessId, String sku);

    boolean existsByBusinessIdAndBarcode(UUID businessId, String barcode);

    @Query("SELECT p FROM Product p WHERE p.businessId = :businessId " +
           "AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR p.barcode = :q)")
    Page<Product> search(@Param("businessId") UUID businessId,
                         @Param("q") String q,
                         Pageable pageable);

    Optional<Product> findByBusinessIdAndBarcode(UUID businessId, String barcode);
}