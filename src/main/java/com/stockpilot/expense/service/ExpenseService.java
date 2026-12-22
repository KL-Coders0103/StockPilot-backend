package com.stockpilot.expense.service;

import com.stockpilot.common.exception.AppException;
import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.common.security.TenantContext;

import com.stockpilot.inventory.service.InventoryAccess;

import com.stockpilot.expense.dto.*;
import com.stockpilot.expense.entity.Expense;
import com.stockpilot.expense.repository.ExpenseRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository repository;

    private final InventoryAccess access;

    private Expense findExpense(

            UUID id,

            UUID businessId,

            UUID branchId) {

        return repository

                .findByIdAndBusinessIdAndBranchIdAndStatus(

                        id,

                        businessId,

                        branchId,

                        "ACTIVE"
                )

                .orElseThrow(() ->
                        AppException.notFound(
                                "Expense not found"));
    }

    // CREATE EXPENSE

    @Transactional
    @Auditable(
    	    entityType = "EXPENSE",
    	    action = "CREATE"
    	)
    public ExpenseResponse create(
            ExpenseRequest request) {

        TenantContext context = access.require(
                request.branchId(), true, true);

        Instant now = Instant.now();

        Expense expense = Expense.builder()

                .id(UUID.randomUUID())

                .businessId(context.getBusinessId())

                .branchId(request.branchId())

                .category(request.category().trim())

                .description(request.description())

                .amount(request.amount())

                .expenseDate(request.expenseDate())

                .status("ACTIVE")

                .createdBy(context.getUserId())

                .createdAt(now)

                .updatedAt(now)

                .build();

        return ExpenseResponse.from(
                repository.save(expense)
        );
    }

    // GET ALL EXPENSES

    @Transactional(readOnly = true)
    public List<ExpenseResponse> list(

            UUID branchId,

            LocalDate from,

            LocalDate to) {

        if (from != null && to != null
                && from.isAfter(to)) {

            throw AppException.badRequest(
                    "Invalid expense date range");
        }

        UUID businessId = access.require(
                branchId, false, true)
                .getBusinessId();

        return repository

                .findByBusinessIdAndBranchIdAndStatusOrderByExpenseDateDesc(

                        businessId,

                        branchId,

                        "ACTIVE"
                )

                .stream()

                .filter(e -> from == null
                        || !e.getExpenseDate().isBefore(from))

                .filter(e -> to == null
                        || !e.getExpenseDate().isAfter(to))

                .map(ExpenseResponse::from)

                .toList();
    }

    // GET EXPENSE DETAILS

    @Transactional(readOnly = true)
    public ExpenseResponse get(

            UUID id,

            UUID branchId) {

        UUID businessId = access.require(
                branchId, false, true)
                .getBusinessId();

        return ExpenseResponse.from(
                findExpense(id, businessId, branchId)
        );
    }

    // UPDATE EXPENSE

    @Transactional
    @Auditable(
    	    entityType = "EXPENSE",
    	    action = "UPDATE"
    	)
    public ExpenseResponse update(

            UUID id,

            UUID branchId,

            UpdateExpenseRequest request) {

        UUID businessId = access.require(
                branchId, true, true)
                .getBusinessId();

        Expense expense = findExpense(
                id, businessId, branchId);

        if (request.category() != null) {

            if (request.category().isBlank()) {

                throw AppException.badRequest(
                        "Category cannot be blank");
            }

            expense.setCategory(
                    request.category().trim());
        }

        if (request.description() != null) {

            expense.setDescription(
                    request.description());
        }

        if (request.amount() != null) {

            expense.setAmount(request.amount());
        }

        if (request.expenseDate() != null) {

            expense.setExpenseDate(
                    request.expenseDate());
        }

        expense.setUpdatedAt(Instant.now());

        return ExpenseResponse.from(
                repository.save(expense)
        );
    }

    // SOFT DELETE EXPENSE

    @Transactional
    @Auditable(
    	    entityType = "EXPENSE",
    	    action = "ARCHIVE"
    	)
    public ExpenseResponse delete(

            UUID id,

            UUID branchId) {

        UUID businessId = access.require(
                branchId, true, true)
                .getBusinessId();

        Expense expense = findExpense(
                id, businessId, branchId);

        expense.setStatus("VOID");

        expense.setUpdatedAt(Instant.now());

        return ExpenseResponse.from(
                repository.save(expense)
        );
    }

    // TOTAL EXPENSE

    @Transactional(readOnly = true)
    public BigDecimal total(

            UUID branchId,

            LocalDate from,

            LocalDate to) {

        return list(branchId, from, to)

                .stream()

                .map(ExpenseResponse::amount)

                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }
}