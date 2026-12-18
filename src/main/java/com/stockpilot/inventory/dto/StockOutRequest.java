package com.stockpilot.inventory.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record StockOutRequest(

        @NotNull UUID requestId,

        @NotNull UUID branchId,

        @NotNull UUID productId,

        @NotNull
        @DecimalMin("0.001")
        @Digits(integer = 16, fraction = 3)
        BigDecimal quantity,

        @NotBlank
        @Size(max = 250)
        String reason

) {}