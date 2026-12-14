package com.stockpilot.supplierportal.service;

import com.stockpilot.auth.dto.AuthResponse;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.JwtService;
import com.stockpilot.common.security.PrincipalType;
import com.stockpilot.supplierportal.dto.SupplierLoginRequest;
import com.stockpilot.supplierportal.entity.SupplierPortalUser;
import com.stockpilot.supplierportal.repository.SupplierPortalUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SupplierPortalAuthService {

    private final SupplierPortalUserRepository repo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse login(SupplierLoginRequest req) {
        SupplierPortalUser user = repo.findByEmail(req.email())
            .orElseThrow(() -> AppException.unauthorized("Invalid credentials"));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw AppException.unauthorized("Invalid credentials");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw AppException.forbidden("Account inactive");
        }

        String access = jwtService.generatePortalAccessToken(
            user.getId(), user.getBusinessId(), user.getSupplierId(), null,
            PrincipalType.SUPPLIER_PORTAL);
        return new AuthResponse(access, null, user.getId(), user.getBusinessId(),
            "SUPPLIER", PrincipalType.SUPPLIER_PORTAL.name());
    }
}