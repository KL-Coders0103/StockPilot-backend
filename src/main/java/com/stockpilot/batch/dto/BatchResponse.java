package com.stockpilot.batch.dto;

import com.stockpilot.batch.entity.Batch;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

public record BatchResponse(

        UUID id,
        UUID branchId,
        UUID productId,
        String batchNumber,
        LocalDate manufacturingDate,
        LocalDate expiryDate,
        BigDecimal quantity,
        BigDecimal reservedQuantity,
        BigDecimal unitCost,
        String status,
        boolean expired,
        BigDecimal sellableQuantity

) {

    public static BatchResponse from(Batch batch) {

        LocalDate today = LocalDate.now(ZoneOffset.UTC);

        boolean expired =
                batch.getExpiryDate() != null
                && batch.getExpiryDate().isBefore(today);

        BigDecimal sellable =
                expired || !"ACTIVE".equals(batch.getStatus())
                ? BigDecimal.ZERO
                : batch.getQuantity()
                       .subtract(batch.getReservedQuantity());

        return new BatchResponse(
                batch.getId(),
                batch.getBranchId(),
                batch.getProductId(),
                batch.getBatchNumber(),
                batch.getManufacturingDate(),
                batch.getExpiryDate(),
                batch.getQuantity(),
                batch.getReservedQuantity(),
                batch.getUnitCost(),
                batch.getStatus(),
                expired,
                sellable
        );
    }
}