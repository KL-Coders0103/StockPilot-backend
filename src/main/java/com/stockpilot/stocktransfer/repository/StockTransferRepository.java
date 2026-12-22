package com.stockpilot.stocktransfer.repository;

import com.stockpilot.stocktransfer.entity.StockTransfer;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockTransferRepository
        extends JpaRepository<StockTransfer, UUID> {

    boolean existsByBusinessIdAndRequestId(

            UUID businessId,

            UUID requestId
    );

    Optional<StockTransfer> findByIdAndBusinessId(

            UUID id,

            UUID businessId
    );

    @Query("""
        SELECT t FROM StockTransfer t
        WHERE t.businessId = :businessId
        AND (
            t.sourceBranchId = :branchId
            OR t.destinationBranchId = :branchId
        )
        ORDER BY t.createdAt DESC
        """)
    List<StockTransfer> findByBranch(

            @Param("businessId") UUID businessId,

            @Param("branchId") UUID branchId
    );
}