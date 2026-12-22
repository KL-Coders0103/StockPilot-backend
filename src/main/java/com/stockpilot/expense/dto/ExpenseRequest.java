package com.stockpilot.expense.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseRequest(

        @NotNull
        UUID branchId,

        @NotBlank
        @Size(max = 100)
        String category,

        @Size(max = 500)
        String description,

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 12, fraction = 2)
        BigDecimal amount,

        @NotNull
        LocalDate expenseDate

) {}