package com.stockpilot.batch.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateBatchRequest(

        @Size(min = 1, max = 100)
        String batchNumber,

        LocalDate manufacturingDate,

        LocalDate expiryDate

) {}