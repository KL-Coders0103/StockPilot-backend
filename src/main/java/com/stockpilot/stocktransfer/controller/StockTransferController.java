package com.stockpilot.stocktransfer.controller;

import com.stockpilot.common.response.ApiResponse;

import com.stockpilot.stocktransfer.dto.*;
import com.stockpilot.stocktransfer.service.StockTransferService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory/transfers")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('OWNER','MANAGER')")
public class StockTransferController {

    private final StockTransferService service;

    @PostMapping
    public ApiResponse<TransferResponse> create(

            @Valid
            @RequestBody CreateTransferRequest request) {

        return ApiResponse.ok(

                "Stock transferred successfully",

                service.create(request)
        );
    }

    @GetMapping
    public ApiResponse<List<TransferResponse>> list(

            @RequestParam UUID branchId) {

        return ApiResponse.ok(
                service.list(branchId));
    }

    @GetMapping("/{id}")
    public ApiResponse<TransferResponse> get(

            @PathVariable UUID id,

            @RequestParam UUID branchId) {

        return ApiResponse.ok(
                service.get(id, branchId));
    }
}