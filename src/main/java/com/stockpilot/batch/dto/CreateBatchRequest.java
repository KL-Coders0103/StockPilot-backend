package com.stockpilot.batch.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.UUID;

public record CreateBatchRequest(

        @NotNull UUID branchId,

        @NotNull UUID productId,

        @NotBlank
        @Size(max = 100)
        String batchNumber,

        LocalDate manufacturingDate,

        LocalDate expiryDate

) {}