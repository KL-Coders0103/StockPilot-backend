package com.stockpilot.stocktransfer.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateTransferRequest(

        @NotNull
        UUID requestId,

        @NotNull
        UUID sourceBranchId,

        @NotNull
        UUID destinationBranchId,

        @Size(max = 500)
        String notes,

        @NotEmpty
        @Size(max = 100)
        List<@NotNull @Valid TransferItemRequest> items

) {

    public record TransferItemRequest(

            @NotNull
            UUID batchId,

            @NotNull
            @DecimalMin("0.001")
            @Digits(integer = 16, fraction = 3)
            BigDecimal quantity

    ) {}
}