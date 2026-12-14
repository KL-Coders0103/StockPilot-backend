package com.stockpilot.customerportal.service;

import com.stockpilot.auth.dto.AuthResponse;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.JwtService;
import com.stockpilot.common.security.PrincipalType;
import com.stockpilot.customerportal.dto.CustomerLoginRequest;
import com.stockpilot.customerportal.entity.CustomerPortalUser;
import com.stockpilot.customerportal.repository.CustomerPortalUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerPortalAuthService {

    private final CustomerPortalUserRepository repo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse login(CustomerLoginRequest req) {
        CustomerPortalUser user = repo.findByEmail(req.email())
            .orElseThrow(() -> AppException.unauthorized("Invalid credentials"));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw AppException.unauthorized("Invalid credentials");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw AppException.forbidden("Account inactive");
        }

        String access = jwtService.generatePortalAccessToken(
            user.getId(), user.getBusinessId(), null, user.getCustomerId(),
            PrincipalType.CUSTOMER_PORTAL);
        return new AuthResponse(access, null, user.getId(), user.getBusinessId(),
            "CUSTOMER", PrincipalType.CUSTOMER_PORTAL.name());
    }
}