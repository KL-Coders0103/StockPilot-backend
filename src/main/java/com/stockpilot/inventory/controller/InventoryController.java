package com.stockpilot.inventory.controller;

import com.stockpilot.common.response.ApiResponse;
import com.stockpilot.inventory.dto.*;
import com.stockpilot.inventory.service.InventoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('OWNER','MANAGER','INVENTORY_STAFF')")
public class InventoryController {

    private final InventoryService service;

    @GetMapping
    public ApiResponse<List<InventoryResponse>> list(
            @RequestParam UUID branchId) {

        return ApiResponse.ok(service.list(branchId));
    }

    @GetMapping("/{productId}")
    public ApiResponse<InventoryResponse> getProductInventory(
            @PathVariable UUID productId,
            @RequestParam UUID branchId) {

        return ApiResponse.ok(
                service.getProductInventory(
                        productId, branchId));
    }

    @PostMapping("/stock-in")
    public ApiResponse<StockMovementResponse> stockIn(
            @Valid @RequestBody StockInRequest request) {

        return ApiResponse.ok(
                "Stock added successfully",
                service.stockIn(request)
        );
    }

    @PostMapping("/stock-out")
    public ApiResponse<List<StockMovementResponse>> stockOut(
            @Valid @RequestBody StockOutRequest request) {

        return ApiResponse.ok(
                "Stock deducted successfully",
                service.stockOut(request)
        );
    }

    @PostMapping("/adjustments")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<StockMovementResponse> adjust(
            @Valid @RequestBody AdjustmentRequest request) {

        return ApiResponse.ok(
                "Stock adjusted successfully",
                service.adjust(request)
        );
    }

    @GetMapping("/movements")
    public ApiResponse<Page<StockMovementResponse>> movements(
            @RequestParam UUID branchId,
            @RequestParam(required = false) UUID productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ApiResponse.ok(
                service.movements(
                        branchId, productId, page, size)
        );
    }

    @GetMapping("/low-stock")
    public ApiResponse<List<InventoryResponse>> lowStock(
            @RequestParam UUID branchId,
            @RequestParam(defaultValue = "10")
            BigDecimal threshold) {

        return ApiResponse.ok(
                service.lowStock(branchId, threshold));
    }

    @GetMapping("/summary")
    public ApiResponse<InventorySummaryResponse> summary(
            @RequestParam UUID branchId) {

        return ApiResponse.ok(service.summary(branchId));
    }

    @GetMapping("/valuation")
    public ApiResponse<BigDecimal> valuation(
            @RequestParam UUID branchId) {

        return ApiResponse.ok(service.valuation(branchId));
    }
}