package com.stockpilot.expense.controller;

import com.stockpilot.common.response.ApiResponse;

import com.stockpilot.expense.dto.*;
import com.stockpilot.expense.service.ExpenseService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/expenses")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('OWNER','MANAGER')")
public class ExpenseController {

    private final ExpenseService service;

    @PostMapping
    public ApiResponse<ExpenseResponse> create(

            @Valid
            @RequestBody ExpenseRequest request) {

        return ApiResponse.ok(

                "Expense created successfully",

                service.create(request)
        );
    }

    @GetMapping
    public ApiResponse<List<ExpenseResponse>> list(

            @RequestParam UUID branchId,

            @RequestParam(required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam(required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE)
            LocalDate to) {

        return ApiResponse.ok(
                service.list(branchId, from, to));
    }

    @GetMapping("/{id}")
    public ApiResponse<ExpenseResponse> get(

            @PathVariable UUID id,

            @RequestParam UUID branchId) {

        return ApiResponse.ok(
                service.get(id, branchId));
    }

    @PatchMapping("/{id}")
    public ApiResponse<ExpenseResponse> update(

            @PathVariable UUID id,

            @RequestParam UUID branchId,

            @Valid
            @RequestBody UpdateExpenseRequest request) {

        return ApiResponse.ok(

                "Expense updated successfully",

                service.update(id, branchId, request)
        );
    }

    @DeleteMapping("/{id}")
    public ApiResponse<ExpenseResponse> delete(

            @PathVariable UUID id,

            @RequestParam UUID branchId) {

        return ApiResponse.ok(

                "Expense removed successfully",

                service.delete(id, branchId)
        );
    }

    @GetMapping("/total")
    public ApiResponse<BigDecimal> total(

            @RequestParam UUID branchId,

            @RequestParam(required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam(required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE)
            LocalDate to) {

        return ApiResponse.ok(
                service.total(branchId, from, to));
    }
}