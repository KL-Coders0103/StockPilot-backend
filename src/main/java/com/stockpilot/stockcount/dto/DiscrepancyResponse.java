package com.stockpilot.stockcount.dto;

import com.stockpilot.stockcount.entity.StockCountItem;

import java.math.BigDecimal;
import java.util.UUID;

public record DiscrepancyResponse(

        UUID itemId,
        UUID productId,
        UUID batchId,
        BigDecimal systemQuantity,
        BigDecimal countedQuantity,
        BigDecimal discrepancy,
        BigDecimal adjustmentCost,
        String discrepancyStatus

) {

    public static DiscrepancyResponse from(
            StockCountItem item) {

        BigDecimal difference = null;

        String status = "PENDING";

        if (item.getCountedQuantity() != null) {

            difference = item.getCountedQuantity()
                    .subtract(item.getSystemQuantity());

            status = difference.signum() == 0
                    ? "MATCHED"
                    : difference.signum() > 0
                        ? "EXCESS"
                        : "SHORTAGE";
        }

        return new DiscrepancyResponse(

                item.getId(),
                item.getProductId(),
                item.getBatchId(),
                item.getSystemQuantity(),
                item.getCountedQuantity(),
                difference,
                item.getAdjustmentCost(),
                status
        );
    }
}