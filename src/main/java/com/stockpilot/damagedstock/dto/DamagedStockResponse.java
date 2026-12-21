package com.stockpilot.damagedstock.dto;

import com.stockpilot.damagedstock.entity.DamagedStock;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DamagedStockResponse(

        UUID id,

        UUID branchId,

        UUID productId,

        UUID batchId,

        UUID movementId,

        BigDecimal quantity,

        BigDecimal unitCost,

        BigDecimal lossAmount,

        String reason,

        UUID recordedBy,

        Instant createdAt

) {

    public static DamagedStockResponse from(
            DamagedStock damage) {

        return new DamagedStockResponse(

                damage.getId(),

                damage.getBranchId(),

                damage.getProductId(),

                damage.getBatchId(),

                damage.getMovementId(),

                damage.getQuantity(),

                damage.getUnitCost(),

                damage.getLossAmount(),

                damage.getReason(),

                damage.getRecordedBy(),

                damage.getCreatedAt()
        );
    }
}