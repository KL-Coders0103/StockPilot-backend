package com.stockpilot.customer.controller;

import com.stockpilot.customer.dto.*;
import com.stockpilot.customer.service.CustomerService;
import com.stockpilot.common.response.ApiResponse;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')")
public class CustomerController {

    private final CustomerService service;

    // CREATE CUSTOMER

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<CustomerResponse> create(

            @Valid
            @RequestBody CustomerRequest request) {

        return ApiResponse.ok(

                "Customer created successfully",

                service.create(request)
        );
    }

    // GET ALL CUSTOMERS

    @GetMapping
    public ApiResponse<List<CustomerResponse>> list() {

        return ApiResponse.ok(service.list());
    }

    // GET CUSTOMER BY ID

    @GetMapping("/{id}")
    public ApiResponse<CustomerResponse> get(

            @PathVariable UUID id) {

        return ApiResponse.ok(service.get(id));
    }

    // UPDATE CUSTOMER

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

    // SEARCH CUSTOMERS

    @GetMapping("/search")
    public ApiResponse<List<CustomerResponse>> search(

            @RequestParam String keyword) {

        return ApiResponse.ok(
                service.search(keyword)
        );
    }

    // CUSTOMER SALES HISTORY

    @GetMapping("/{id}/sales")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<List<CustomerSaleResponse>> sales(

            @PathVariable UUID id) {

        return ApiResponse.ok(service.sales(id));
    }

    // INVITE CUSTOMER TO PORTAL

    @PostMapping("/{id}/invite-to-portal")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<CustomerResponse> inviteToPortal(

            @PathVariable UUID id,

            @Valid
            @RequestBody CustomerPortalInviteRequest request) {

        return ApiResponse.ok(

                "Customer portal account created",

                service.inviteToPortal(id, request)
        );
    }

    // REVOKE CUSTOMER PORTAL ACCESS

    @PostMapping("/{id}/revoke-portal")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<CustomerResponse> revokePortal(

            @PathVariable UUID id) {

        return ApiResponse.ok(

                "Customer portal access revoked",

                service.revokePortal(id)
        );
    }
}