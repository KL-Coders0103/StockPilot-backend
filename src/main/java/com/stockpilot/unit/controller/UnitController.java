package com.stockpilot.unit.controller;

import com.stockpilot.common.response.ApiResponse;
import com.stockpilot.unit.dto.UnitRequest;
import com.stockpilot.unit.dto.UnitResponse;
import com.stockpilot.unit.service.UnitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/units")
@RequiredArgsConstructor
public class UnitController {

    private final UnitService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','INVENTORY_STAFF')")
    public ApiResponse<List<UnitResponse>> list() {
        return ApiResponse.ok(service.list());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<UnitResponse> create(@Valid @RequestBody UnitRequest req) {
        return ApiResponse.ok("Unit created", service.create(req));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<UnitResponse> update(@PathVariable UUID id,
                                            @RequestBody UnitRequest req) {
        return ApiResponse.ok("Unit updated", service.update(id, req));
    }
}