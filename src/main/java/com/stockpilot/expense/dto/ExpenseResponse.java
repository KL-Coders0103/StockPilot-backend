package com.stockpilot.expense.dto;

import com.stockpilot.expense.entity.Expense;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseResponse(

        UUID id,

        UUID branchId,

        String category,

        String description,

        BigDecimal amount,

        LocalDate expenseDate,

        String status,

        UUID createdBy,

        Instant createdAt,

        Instant updatedAt

) {

    public static ExpenseResponse from(Expense expense) {

        return new ExpenseResponse(

                expense.getId(),

                expense.getBranchId(),

                expense.getCategory(),

                expense.getDescription(),

                expense.getAmount(),

                expense.getExpenseDate(),

                expense.getStatus(),

                expense.getCreatedBy(),

                expense.getCreatedAt(),

                expense.getUpdatedAt()
        );
    }
}