package com.stockpilot.stockcount.controller;

import com.stockpilot.stockcount.dto.*;
import com.stockpilot.stockcount.service.StockCountService;

import com.stockpilot.common.response.ApiResponse;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory/stock-counts")
@RequiredArgsConstructor
@PreAuthorize(
    "hasAnyRole('OWNER','MANAGER','INVENTORY_STAFF')"
)
public class StockCountController {

    private final StockCountService service;

    @PostMapping
    public ApiResponse<StockCountResponse> create(

            @Valid
            @RequestBody CreateCountRequest request) {

        return ApiResponse.ok(

                "Stock count created",

                service.create(request)
        );
    }

    @GetMapping
    public ApiResponse<List<StockCountResponse>> list(

            @RequestParam UUID branchId) {

        return ApiResponse.ok(service.list(branchId));
    }

    @GetMapping("/{id}")
    public ApiResponse<StockCountResponse> get(

            @PathVariable UUID id,

            @RequestParam UUID branchId) {

        return ApiResponse.ok(
                service.get(id, branchId));
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<StockCountResponse> submit(

            @PathVariable UUID id,

            @RequestParam UUID branchId,

            @Valid
            @RequestBody SubmitCountRequest request) {

        return ApiResponse.ok(

                "Stock count submitted",

                service.submit(id, branchId, request)
        );
    }

    @GetMapping("/{id}/discrepancies")
    public ApiResponse<List<DiscrepancyResponse>>
            discrepancies(

            @PathVariable UUID id,

            @RequestParam UUID branchId) {

        return ApiResponse.ok(
                service.discrepancies(id, branchId));
    }

    @PostMapping("/{id}/reconcile")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<StockCountResponse> reconcile(

            @PathVariable UUID id,

            @RequestParam UUID branchId) {

        return ApiResponse.ok(

                "Stock count reconciled successfully",

                service.reconcile(id, branchId)
        );
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<StockCountResponse> cancel(

            @PathVariable UUID id,

            @RequestParam UUID branchId) {

        return ApiResponse.ok(

                "Stock count cancelled",

                service.cancel(id, branchId)
        );
    }
}