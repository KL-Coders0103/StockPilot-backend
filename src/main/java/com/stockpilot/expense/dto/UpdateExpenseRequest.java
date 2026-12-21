package com.stockpilot.expense.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateExpenseRequest(

        @Size(min = 1, max = 100)
        String category,

        @Size(max = 500)
        String description,

        @DecimalMin("0.01")
        @Digits(integer = 12, fraction = 2)
        BigDecimal amount,

        LocalDate expenseDate

) {}