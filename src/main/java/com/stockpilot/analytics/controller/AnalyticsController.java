package com.stockpilot.analytics.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.stockpilot.analytics.dto.BranchAnalyticsResponse;
import com.stockpilot.analytics.dto.DashboardResponse;
import com.stockpilot.analytics.dto.InventoryAnalyticsResponse;
import com.stockpilot.analytics.dto.ProfitAnalyticsResponse;
import com.stockpilot.analytics.dto.SalesAnalyticsResponse;
import com.stockpilot.analytics.dto.TopProductResponse;
import com.stockpilot.analytics.service.AnalyticsService;
import com.stockpilot.common.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService service;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<DashboardResponse> dashboard() {
        return ApiResponse.ok(service.dashboard());
    }

    @GetMapping("/sales")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<SalesAnalyticsResponse> sales() {
        return ApiResponse.ok(service.salesAnalytics());
    }

    @GetMapping("/profit")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<ProfitAnalyticsResponse> profit() {
        return ApiResponse.ok(service.profitAnalytics());
    }

    @GetMapping("/top-products")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<List<TopProductResponse>> topProducts(
            @RequestParam(defaultValue = "5") int limit) {
        return ApiResponse.ok(service.topProducts(limit));
    }

    @GetMapping("/branch")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<List<BranchAnalyticsResponse>> branch() {
        return ApiResponse.ok(service.branchAnalytics());
    }

    @GetMapping("/inventory")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<InventoryAnalyticsResponse> inventory() {
        return ApiResponse.ok(service.inventoryAnalytics());
    }
}
