package com.stockpilot.salesreturns.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.stockpilot.common.response.ApiResponse;
import com.stockpilot.salesreturns.dto.CreateSalesReturnRequest;
import com.stockpilot.salesreturns.dto.SalesReturnResponse;
import com.stockpilot.salesreturns.service.SalesReturnService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/sales-returns")
@RequiredArgsConstructor
public class SalesReturnController {

    private final SalesReturnService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<Page<SalesReturnResponse>> list(
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok(service.list(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<SalesReturnResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')")
    public ApiResponse<SalesReturnResponse> create(
            @Valid @RequestBody CreateSalesReturnRequest req) {
        return ApiResponse.ok("Sales return created", service.create(req));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')")
    public ApiResponse<SalesReturnResponse> submit(@PathVariable UUID id) {
        return ApiResponse.ok("Sales return submitted", service.submit(id));
    }
}
