package com.stockpilot.batch.repository;

import com.stockpilot.batch.entity.Batch;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BatchRepository
        extends JpaRepository<Batch, UUID> {

    List<Batch> findByBusinessIdAndBranchId(
            UUID businessId, UUID branchId);

    Optional<Batch> findByIdAndBusinessIdAndBranchId(
            UUID id, UUID businessId, UUID branchId);

    boolean existsByBusinessIdAndBranchIdAndProductIdAndBatchNumber(
            UUID businessId,
            UUID branchId,
            UUID productId,
            String batchNumber
    );

    @Query(value = """
        SELECT *
        FROM batches
        WHERE business_id = :businessId
        AND branch_id = :branchId
        AND product_id = :productId
        ORDER BY expiry_date NULLS LAST, created_at, id
        """, nativeQuery = true)
    List<Batch> findFefoBatches(
            @Param("businessId") UUID businessId,
            @Param("branchId") UUID branchId,
            @Param("productId") UUID productId
    );
    
    
    //new added code
    
    
    Optional<Batch>
    findByBusinessIdAndBranchIdAndProductIdAndBatchNumber(

            UUID businessId,

            UUID branchId,

            UUID productId,

            String batchNumber
    );
}