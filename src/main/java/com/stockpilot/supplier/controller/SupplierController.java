package com.stockpilot.supplier.controller;

import com.stockpilot.common.response.ApiResponse;
import com.stockpilot.supplier.dto.*;
import com.stockpilot.supplier.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<Page<SupplierResponse>> list(
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok(service.list(pageable));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<Page<SupplierResponse>> search(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok(service.search(q, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<SupplierResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<SupplierResponse> create(
            @Valid @RequestBody CreateSupplierRequest req) {
        return ApiResponse.ok("Supplier created", service.create(req));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<SupplierResponse> update(
            @PathVariable UUID id,
            @RequestBody UpdateSupplierRequest req) {
        return ApiResponse.ok("Supplier updated", service.update(id, req));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<SupplierResponse> setStatus(
            @PathVariable UUID id,
            @RequestBody Map<String, String> body) {
        return ApiResponse.ok("Status updated", service.setStatus(id, body.get("status")));
    }

    @PostMapping("/{id}/invite-to-portal")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<SupplierResponse> inviteToPortal(@PathVariable UUID id) {
        return ApiResponse.ok("Portal access enabled", service.inviteToPortal(id));
    }

    @PostMapping("/{id}/revoke-portal")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<SupplierResponse> revokePortal(@PathVariable UUID id) {
        return ApiResponse.ok("Portal access revoked", service.revokePortal(id));
    }
}