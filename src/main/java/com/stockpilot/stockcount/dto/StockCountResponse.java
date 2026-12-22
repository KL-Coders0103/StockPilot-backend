package com.stockpilot.stockcount.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record StockCountResponse(

        UUID id,
        String countNumber,
        UUID branchId,
        String status,
        String notes,
        UUID createdBy,
        UUID reconciledBy,
        Instant createdAt,
        Instant submittedAt,
        Instant reconciledAt,
        List<DiscrepancyResponse> items

) {}