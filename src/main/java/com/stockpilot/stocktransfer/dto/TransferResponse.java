package com.stockpilot.stocktransfer.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TransferResponse(

        UUID id,
        String transferNumber,
        UUID sourceBranchId,
        UUID destinationBranchId,
        String status,
        String notes,
        UUID createdBy,
        Instant createdAt,
        List<TransferItemResponse> items

) {

    public record TransferItemResponse(

            UUID productId,
            UUID sourceBatchId,
            UUID destinationBatchId,
            BigDecimal quantity,
            BigDecimal unitCost,
            UUID outgoingMovementId,
            UUID incomingMovementId

    ) {}
}