package com.stockpilot.common.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final BusinessMemberAuthFilter businessFilter;
    private final PortalPrincipalAuthFilter portalFilter;
    private final CorsConfigurationSource corsConfigurationSource;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(c -> c.configurationSource(corsConfigurationSource))
            .csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers(
                    "/api/v1/auth/**",
                    "/api/v1/supplier-portal/auth/**",
                    "/api/v1/customer-portal/auth/**",
                    "/api/v1/dev/**",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/v3/api-docs/swagger-config",
                    "/webjars/**",
                    "/actuator/health"
                ).permitAll()
                .requestMatchers("/api/v1/supplier-portal/**").hasRole("SUPPLIER_PORTAL")
                .requestMatchers("/api/v1/customer-portal/**").hasRole("CUSTOMER_PORTAL")
                .anyRequest().authenticated()
            )
            .addFilterBefore(businessFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterAfter(portalFilter, BusinessMemberAuthFilter.class);

        return http.build();
    }
}