package com.stockpilot.inventory.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record StockInRequest(

        @NotNull UUID requestId,

        @NotNull UUID branchId,

        @NotNull UUID batchId,

        @NotNull
        @DecimalMin("0.001")
        @Digits(integer = 16, fraction = 3)
        BigDecimal quantity,

        @NotNull
        @DecimalMin("0")
        @Digits(integer = 13, fraction = 6)
        BigDecimal unitCost,

        @NotBlank
        @Size(max = 250)
        String reason

) {}