package com.stockpilot.branch.controller;

import com.stockpilot.branch.dto.*;
import com.stockpilot.branch.service.BranchService;
import com.stockpilot.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/branches")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<List<BranchResponse>> list() {
        return ApiResponse.ok(service.list());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<BranchResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<BranchResponse> create(@Valid @RequestBody CreateBranchRequest req) {
        return ApiResponse.ok("Branch created", service.create(req));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<BranchResponse> update(@PathVariable UUID id,
                                              @RequestBody UpdateBranchRequest req) {
        return ApiResponse.ok("Branch updated", service.update(id, req));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<BranchResponse> setStatus(@PathVariable UUID id,
                                                 @RequestBody Map<String, String> body) {
        return ApiResponse.ok("Status updated", service.setStatus(id, body.get("status")));
    }
}