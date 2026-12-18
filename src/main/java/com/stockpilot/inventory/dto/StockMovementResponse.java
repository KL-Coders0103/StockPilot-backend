package com.stockpilot.inventory.dto;

import com.stockpilot.inventory.entity.StockMovement;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record StockMovementResponse(

        UUID id,
        UUID branchId,
        UUID productId,
        UUID batchId,
        String movementType,
        BigDecimal quantityChange,
        BigDecimal quantityAfter,
        BigDecimal unitCost,
        String reason,
        UUID createdBy,
        Instant createdAt

) {

    public static StockMovementResponse from(StockMovement movement) {

        return new StockMovementResponse(
                movement.getId(),
                movement.getBranchId(),
                movement.getProductId(),
                movement.getBatchId(),
                movement.getMovementType(),
                movement.getQuantityChange(),
                movement.getQuantityAfter(),
                movement.getUnitCost(),
                movement.getReason(),
                movement.getCreatedBy(),
                movement.getCreatedAt()
        );
    }
}