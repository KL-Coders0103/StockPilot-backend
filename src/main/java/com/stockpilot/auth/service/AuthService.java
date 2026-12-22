package com.stockpilot.auth.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.auth.dto.AuthResponse;
import com.stockpilot.auth.dto.LoginRequest;
import com.stockpilot.auth.dto.RegisterOwnerRequest;
import com.stockpilot.auth.entity.RefreshToken;
import com.stockpilot.auth.repository.RefreshTokenRepository;
import com.stockpilot.auth.entity.PasswordResetToken;
import com.stockpilot.auth.repository.PasswordResetTokenRepository;
import com.stockpilot.business.entity.Business;
import com.stockpilot.business.entity.BusinessMember;
import com.stockpilot.business.repository.BusinessMemberRepository;
import com.stockpilot.business.repository.BusinessRepository;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.JwtService;
import com.stockpilot.common.security.PrincipalType;
import com.stockpilot.common.security.Role;
import com.stockpilot.user.entity.User;
import com.stockpilot.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final BusinessRepository businessRepo;
    private final BusinessMemberRepository memberRepo;
    private final RefreshTokenRepository refreshRepo;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetTokenRepository passwordResetRepo;
    private final JwtService jwtService;

    @Transactional
    @Auditable(entityType = "USER", action = "REGISTER_OWNER")
    public AuthResponse registerOwner(RegisterOwnerRequest req) {
    	if (userRepo.existsByEmail(req.email())) {
    	    throw AppException.conflict("Email already in use");
    	}
        Instant now = Instant.now();

        User user = User.builder()
            .id(UUID.randomUUID())
            .name(req.name())
            .email(req.email())
            .passwordHash(passwordEncoder.encode(req.password()))
            .status("ACTIVE")
            .createdAt(now)
            .updatedAt(now)
            .build();
        userRepo.save(user);

        Business business = Business.builder()
            .id(UUID.randomUUID())
            .name(req.businessName())
            .slug(generateSlug(req.businessName()))
            .businessType(req.businessType())
            .status("ACTIVE")
            .defaultCurrency("INR")
            .reportingCurrency("INR")
            .createdAt(now)
            .build();
        businessRepo.save(business);

        BusinessMember member = BusinessMember.builder()
            .id(UUID.randomUUID())
            .businessId(business.getId())
            .userId(user.getId())
            .role(Role.OWNER)
            .status("ACTIVE")
            .createdAt(now)
            .build();
        memberRepo.save(member);

        String access = jwtService.generateBusinessAccessToken(user.getId(), business.getId(), Role.OWNER);
        String refresh = generateRefreshToken(user.getId());
        return new AuthResponse(access, refresh, user.getId(), business.getId(),
            Role.OWNER.name(), PrincipalType.BUSINESS_MEMBER.name());
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
    	User user = userRepo.findByEmail(req.email())
    		    .orElseThrow(() -> AppException.unauthorized("Invalid credentials"));
		if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
		    throw AppException.unauthorized("Invalid credentials");
		}
        BusinessMember member = memberRepo.findByUserIdAndStatus(user.getId(), "ACTIVE")
            .stream().findFirst()
            .orElseThrow(() -> new IllegalStateException("No active business membership"));

        String access = jwtService.generateBusinessAccessToken(user.getId(), member.getBusinessId(), member.getRole());
        String refresh = generateRefreshToken(user.getId());
        return new AuthResponse(access, refresh, user.getId(), member.getBusinessId(),
            member.getRole().name(), PrincipalType.BUSINESS_MEMBER.name());
    }

    private String generateRefreshToken(UUID userId) {
        String raw = UUID.randomUUID().toString();
        RefreshToken rt = RefreshToken.builder()
            .id(UUID.randomUUID())
            .userId(userId)
            .tokenHash(sha256(raw))
            .expiresAt(Instant.now().plusSeconds(7 * 24 * 3600))
            .revoked(false)
            .createdAt(Instant.now())
            .build();
        refreshRepo.save(rt);
        return raw;
    }
    
    @Transactional
    @Auditable(entityType = "USER", action = "FORGOT_PASSWORD")
    public void forgotPassword(String email) {
        userRepo.findByEmail(email).ifPresent(user -> {
            String raw = UUID.randomUUID().toString();
            PasswordResetToken prt = PasswordResetToken.builder()
                .id(UUID.randomUUID())
                .userId(user.getId())
                .tokenHash(sha256(raw))
                .expiresAt(Instant.now().plusSeconds(3600)) // 1 hour
                .used(false)
                .createdAt(Instant.now())
                .build();
            passwordResetRepo.save(prt);
            // TODO: send email with reset link containing raw token
            // For now, log it (dev only)
            System.out.println("PASSWORD RESET TOKEN for " + email + ": " + raw);
        });
        // Always return success (don't reveal if email exists)
    }

    @Transactional
    @Auditable(entityType = "USER", action = "RESET_PASSWORD")
    public void resetPassword(String rawToken, String newPassword) {
        String hash = sha256(rawToken);
        PasswordResetToken prt = passwordResetRepo.findByTokenHash(hash)
            .orElseThrow(() -> AppException.badRequest("Invalid reset token"));
        if (prt.isUsed() || prt.getExpiresAt().isBefore(Instant.now())) {
            throw AppException.badRequest("Reset token expired or used");
        }
        User user = userRepo.findById(prt.getUserId())
            .orElseThrow(() -> AppException.badRequest("User not found"));
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(Instant.now());
        userRepo.save(user);

        prt.setUsed(true);
        passwordResetRepo.save(prt);
    }

    private String sha256(String s) {
        try {
            var md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(md.digest(s.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String generateSlug(String name) {
        return name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "")
            + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
    
    @Transactional
	@Auditable(entityType = "AUTH_SESSION", action = "REFRESH")
    public AuthResponse refresh(String rawRefreshToken) {
        String hash = sha256(rawRefreshToken);
        RefreshToken rt = refreshRepo.findByTokenHash(hash)
            .orElseThrow(() -> AppException.unauthorized("Invalid refresh token"));
        if (rt.isRevoked() || rt.getExpiresAt().isBefore(Instant.now())) {
            throw AppException.unauthorized("Refresh token expired or revoked");
        }
        User user = userRepo.findById(rt.getUserId())
            .orElseThrow(() -> AppException.unauthorized("User not found"));
        BusinessMember member = memberRepo.findByUserIdAndStatus(user.getId(), "ACTIVE")
            .stream().findFirst()
            .orElseThrow(() -> AppException.unauthorized("No active membership"));

        // Rotate: revoke old, create new
        rt.setRevoked(true);
        refreshRepo.save(rt);

        String access = jwtService.generateBusinessAccessToken(user.getId(), member.getBusinessId(), member.getRole());
        String newRefresh = generateRefreshToken(user.getId());
        return new AuthResponse(access, newRefresh, user.getId(), member.getBusinessId(),
            member.getRole().name(), PrincipalType.BUSINESS_MEMBER.name());
    }

    @Transactional
    @Auditable(entityType = "AUTH_SESSION", action = "LOGOUT")
    public void logout(String rawRefreshToken) {
        String hash = sha256(rawRefreshToken);
        refreshRepo.findByTokenHash(hash).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshRepo.save(rt);
        });
    }
}