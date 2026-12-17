package com.stockpilot.employee.controller;

import com.stockpilot.common.response.ApiResponse;
import com.stockpilot.common.security.Role;
import com.stockpilot.employee.dto.*;
import com.stockpilot.employee.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<List<EmployeeResponse>> list() {
        return ApiResponse.ok(service.list());
    }

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<EmployeeResponse> create(@Valid @RequestBody CreateEmployeeRequest req) {
        return ApiResponse.ok("Employee created", service.create(req));
    }

    @PatchMapping("/{memberId}")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<EmployeeResponse> update(@PathVariable UUID memberId,
                                                @RequestBody UpdateEmployeeRequest req) {
        return ApiResponse.ok("Employee updated", service.update(memberId, req));
    }

    @PatchMapping("/{memberId}/role")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<EmployeeResponse> changeRole(@PathVariable UUID memberId,
                                                    @RequestBody Map<String, String> body) {
        Role role = Role.valueOf(body.get("role"));
        return ApiResponse.ok("Role changed", service.changeRole(memberId, role));
    }

    @PatchMapping("/{memberId}/status")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<EmployeeResponse> changeStatus(@PathVariable UUID memberId,
                                                      @RequestBody Map<String, String> body) {
        return ApiResponse.ok("Status changed", service.changeStatus(memberId, body.get("status")));
    }
}