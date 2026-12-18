package com.stockpilot.inventory.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record InventorySummaryResponse(

        UUID branchId,

        long totalProducts,

        long unavailableProducts,

        BigDecimal totalInventoryValue

) {}