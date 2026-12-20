package com.stockpilot.audit.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.stockpilot.audit.dto.AuditLogResponse;
import com.stockpilot.audit.service.AuditService;
import com.stockpilot.common.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor

public class AuditController {

    private final AuditService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<Page<AuditLogResponse>> list(
            @RequestParam(required = false) String entityType,
            @PageableDefault(size = 20) Pageable pageable) {
        if (entityType != null) {
            return ApiResponse.ok(service.listByEntityType(entityType, pageable));
        }
        return ApiResponse.ok(service.list(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<AuditLogResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(service.get(id));
    }
}