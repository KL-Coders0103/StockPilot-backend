package com.stockpilot.supplierportal.controller;

import com.stockpilot.auth.dto.AuthResponse;
import com.stockpilot.supplierportal.dto.SupplierLoginRequest;
import com.stockpilot.supplierportal.service.SupplierPortalAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/supplier-portal/auth")
@RequiredArgsConstructor
public class SupplierPortalAuthController {

    private final SupplierPortalAuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody SupplierLoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }
}