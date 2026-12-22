package com.stockpilot.customer.controller;

import com.stockpilot.common.response.ApiResponse;
import com.stockpilot.customer.dto.*;
import com.stockpilot.customer.service.CustomerService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<CustomerResponse> create(
            @Valid
            @RequestBody CreateCustomerRequest request) {

        return ApiResponse.ok(
                "Customer created successfully",
                service.create(request)
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')")
    public ApiResponse<Page<CustomerResponse>> list(

            @RequestParam(required = false)
            String search,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size) {

        return ApiResponse.ok(
                service.list(search, page, size)
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')")
    public ApiResponse<CustomerResponse> get(
            @PathVariable UUID id) {

        return ApiResponse.ok(service.get(id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<CustomerResponse> update(

            @PathVariable UUID id,

            @Valid
            @RequestBody UpdateCustomerRequest request) {

        return ApiResponse.ok(
                "Customer updated successfully",
                service.update(id, request)
        );
    }

    @GetMapping("/{id}/sales")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')")
    public ApiResponse<Page<CustomerSaleResponse>> sales(

            @PathVariable UUID id,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size) {

        return ApiResponse.ok(
                service.sales(id, page, size)
        );
    }
}