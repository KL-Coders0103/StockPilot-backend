package com.stockpilot.customerportal.controller;

import com.stockpilot.auth.dto.AuthResponse;
import com.stockpilot.customerportal.dto.CustomerLoginRequest;
import com.stockpilot.customerportal.service.CustomerPortalAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customer-portal/auth")
@RequiredArgsConstructor
public class CustomerPortalAuthController {

    private final CustomerPortalAuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody CustomerLoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }
}