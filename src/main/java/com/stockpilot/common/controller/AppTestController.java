package com.stockpilot.common.controller;

import com.stockpilot.common.security.TenantContext;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/app")
public class AppTestController {

    @GetMapping("/whoami")
    public Map<String, Object> whoami() {
        var ctx = (TenantContext) SecurityContextHolder.getContext().getAuthentication().getDetails();
        return Map.of(
            "userId", ctx.getUserId(),
            "businessId", ctx.getBusinessId(),
            "role", ctx.getRole().name()
        );
    }

    @GetMapping("/owner-only")
    @PreAuthorize("hasRole('OWNER')")
    public Map<String, String> ownerOnly() {
        return Map.of("message", "Owner access granted");
    }
}