package com.stockpilot.batch.controller;

import com.stockpilot.batch.dto.*;
import com.stockpilot.batch.service.BatchService;
import com.stockpilot.common.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/batches")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('OWNER','MANAGER','INVENTORY_STAFF')")
public class BatchController {

    private final BatchService service;

    @GetMapping
    public ApiResponse<List<BatchResponse>> list(
            @RequestParam UUID branchId,
            @RequestParam(required = false) UUID productId) {

        return ApiResponse.ok(
                service.list(branchId, productId));
    }

    @GetMapping("/{id}")
    public ApiResponse<BatchResponse> get(
            @PathVariable UUID id,
            @RequestParam UUID branchId) {

        return ApiResponse.ok(service.get(id, branchId));
    }

    @PostMapping
    public ApiResponse<BatchResponse> create(
            @Valid @RequestBody CreateBatchRequest request) {

        return ApiResponse.ok(
                "Batch created", service.create(request));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<BatchResponse> update(
            @PathVariable UUID id,
            @RequestParam UUID branchId,
            @Valid @RequestBody UpdateBatchRequest request) {

        return ApiResponse.ok(
                "Batch updated",
                service.update(id, branchId, request));
    }

    @PostMapping("/{id}/quarantine")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<BatchResponse> quarantine(
            @PathVariable UUID id,
            @RequestParam UUID branchId) {

        return ApiResponse.ok(
                "Batch quarantined",
                service.quarantine(id, branchId));
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<BatchResponse> activate(
            @PathVariable UUID id,
            @RequestParam UUID branchId) {

        return ApiResponse.ok(
                "Batch activated",
                service.activate(id, branchId));
    }

    @GetMapping("/{id}/stock")
    public ApiResponse<BatchResponse> stock(
            @PathVariable UUID id,
            @RequestParam UUID branchId) {

        return ApiResponse.ok(service.get(id, branchId));
    }

    @GetMapping("/expiring")
    public ApiResponse<List<BatchResponse>> expiring(
            @RequestParam UUID branchId,
            @RequestParam(defaultValue = "30") int days) {

        return ApiResponse.ok(
                service.expiring(branchId, days));
    }

    @GetMapping("/expired")
    public ApiResponse<List<BatchResponse>> expired(
            @RequestParam UUID branchId) {

        return ApiResponse.ok(service.expired(branchId));
    }
}