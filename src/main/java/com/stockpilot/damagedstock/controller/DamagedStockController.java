package com.stockpilot.damagedstock.controller;

import com.stockpilot.common.response.ApiResponse;

import com.stockpilot.damagedstock.dto.*;
import com.stockpilot.damagedstock.service.DamagedStockService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory/damaged-stock")
@RequiredArgsConstructor
@PreAuthorize(
    "hasAnyRole('OWNER','MANAGER','INVENTORY_STAFF')"
)
public class DamagedStockController {

    private final DamagedStockService service;

    @PostMapping
    public ApiResponse<DamagedStockResponse> record(

            @Valid
            @RequestBody RecordDamageRequest request) {

        return ApiResponse.ok(

                "Damaged stock recorded successfully",

                service.record(request)
        );
    }

    @GetMapping
    public ApiResponse<List<DamagedStockResponse>> list(

            @RequestParam UUID branchId) {

        return ApiResponse.ok(
                service.list(branchId));
    }

    @GetMapping("/{id}")
    public ApiResponse<DamagedStockResponse> get(

            @PathVariable UUID id,

            @RequestParam UUID branchId) {

        return ApiResponse.ok(
                service.get(id, branchId));
    }

    @GetMapping("/total-loss")
    public ApiResponse<BigDecimal> totalLoss(

            @RequestParam UUID branchId) {

        return ApiResponse.ok(
                service.totalLoss(branchId));
    }
}