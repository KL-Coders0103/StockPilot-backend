package com.stockpilot.common.security;

import com.stockpilot.supplierportal.repository.SupplierPortalUserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PortalPrincipalAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final SupplierPortalUserRepository supplierRepo;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
        throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims c = jwtService.parsePortalToken(header.substring(7));
                String type = (String) c.get("type");
                if (PrincipalType.SUPPLIER_PORTAL.name().equals(type)) {
                    UUID portalUserId = UUID.fromString(c.getSubject());
                    UUID businessId = UUID.fromString((String) c.get("businessId"));
                    UUID supplierId = c.get("supplierId") != null ? UUID.fromString((String) c.get("supplierId")) : null;

                    boolean active = supplierRepo.findById(portalUserId)
                        .map(u -> "ACTIVE".equals(u.getStatus()))
                        .orElse(false);

                    if (active) {
                        var auth = new UsernamePasswordAuthenticationToken(
                            portalUserId, null, List.of(new SimpleGrantedAuthority("ROLE_" + PrincipalType.SUPPLIER_PORTAL.name())));
                        auth.setDetails(new PortalContext(businessId, portalUserId, supplierId, PrincipalType.SUPPLIER_PORTAL));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            } catch (Exception ignored) {
                // invalid token -> unauthenticated
            }
        }
        chain.doFilter(req, res);
    }
}