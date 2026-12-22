package com.stockpilot.common.security;

import com.stockpilot.business.entity.BusinessMember;
import com.stockpilot.business.repository.BusinessMemberRepository;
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
public class BusinessMemberAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final BusinessMemberRepository memberRepo;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims c = jwtService.parseBusinessToken(header.substring(7));
                if (PrincipalType.BUSINESS_MEMBER.name().equals(c.get("type"))) {
                    UUID userId = UUID.fromString(c.getSubject());
                    UUID businessId = UUID.fromString((String) c.get("businessId"));
                    Role role = Role.valueOf((String) c.get("role"));

                    BusinessMember m = memberRepo.findByBusinessIdAndUserId(businessId, userId).orElse(null);
                    if (m != null && "ACTIVE".equals(m.getStatus())) {
                        var auth = new UsernamePasswordAuthenticationToken(
                            userId, null, List.of(new SimpleGrantedAuthority("ROLE_" + role.name())));
                        auth.setDetails(new TenantContext(businessId, userId, role));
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