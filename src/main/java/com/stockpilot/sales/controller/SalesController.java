package com.stockpilot.sales.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.stockpilot.common.response.ApiResponse;
import com.stockpilot.sales.dto.CreateSaleRequest;
import com.stockpilot.sales.dto.SaleResponse;
import com.stockpilot.sales.dto.SalesSummaryResponse;
import com.stockpilot.sales.service.SalesService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/sales")
@RequiredArgsConstructor
public class SalesController {

    private final SalesService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')")
    public ApiResponse<Page<SaleResponse>> list(
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok(service.list(pageable));
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')")
    public ApiResponse<SalesSummaryResponse> summary() {
        return ApiResponse.ok(service.summary());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')")
    public ApiResponse<SaleResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')")
    public ApiResponse<SaleResponse> create(@Valid @RequestBody CreateSaleRequest req) {
        return ApiResponse.ok("Sale created", service.create(req));
    }
}
