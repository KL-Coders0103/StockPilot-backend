package com.stockpilot.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.access-expiry}")
    private long accessExpiry;

    @Value("${app.jwt.issuer}")
    private String issuer;

    @Value("${app.jwt.business-audience}")
    private String businessAudience;

    @Value("${app.jwt.portal-audience}")
    private String portalAudience;
    
    @Value("${app.jwt.portal-expiry:86400000}")
    private long portalExpiry;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    public String generateBusinessAccessToken(UUID userId, UUID businessId, Role role) {
        return Jwts.builder()
            .subject(userId.toString())
            .issuer(issuer)
            .audience().add(businessAudience).and()
            .claims(Map.of(
                "businessId", businessId.toString(),
                "role", role.name(),
                "type", PrincipalType.BUSINESS_MEMBER.name()
            ))
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + accessExpiry))
            .signWith(key())
            .compact();
    }
    
    public String generatePortalAccessToken(UUID portalUserId, UUID businessId,
            UUID supplierId, PrincipalType type) {
        var builder = Jwts.builder()
            .subject(portalUserId.toString())
            .issuer(issuer)
            .audience().add(portalAudience).and()
            .claim("businessId", businessId.toString())
            .claim("type", type.name());

        if (supplierId != null) builder.claim("supplierId", supplierId.toString());

        return builder
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + portalExpiry))
            .signWith(key())
            .compact();
    }

    public Claims parseBusinessToken(String token) {
        return Jwts.parser()
            .verifyWith(key())
            .requireIssuer(issuer)
            .requireAudience(businessAudience)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public Claims parsePortalToken(String token) {
        return Jwts.parser()
            .verifyWith(key())
            .requireIssuer(issuer)
            .requireAudience(portalAudience)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}