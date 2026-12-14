package com.stockpilot.business.controller;

import com.stockpilot.business.entity.Business;
import com.stockpilot.business.repository.BusinessRepository;
import com.stockpilot.common.response.ApiResponse;
import com.stockpilot.common.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/businesses")
@RequiredArgsConstructor
public class BusinessController {

    private final BusinessRepository businessRepo;

    @GetMapping("/current")
    public ApiResponse<Map<String, Object>> current() {
        var ctx = (TenantContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
        Business b = businessRepo.findById(ctx.getBusinessId())
            .orElseThrow(() -> new IllegalStateException("Business not found"));

        return ApiResponse.ok(Map.of(
            "id", b.getId(),
            "name", b.getName(),
            "slug", b.getSlug(),
            "businessType", b.getBusinessType(),
            "status", b.getStatus(),
            "defaultCurrency", b.getDefaultCurrency(),
            "reportingCurrency", b.getReportingCurrency(),
            "role", ctx.getRole().name()
        ));
    }
}