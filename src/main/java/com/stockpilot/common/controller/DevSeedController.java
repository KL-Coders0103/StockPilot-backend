package com.stockpilot.common.controller;

import com.stockpilot.common.response.ApiResponse;
import com.stockpilot.common.security.Role;
import com.stockpilot.business.entity.BusinessMember;
import com.stockpilot.business.repository.BusinessMemberRepository;
import com.stockpilot.customerportal.entity.CustomerPortalUser;
import com.stockpilot.customerportal.repository.CustomerPortalUserRepository;
import com.stockpilot.supplierportal.entity.SupplierPortalUser;
import com.stockpilot.supplierportal.repository.SupplierPortalUserRepository;
import com.stockpilot.user.entity.User;
import com.stockpilot.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/v1/dev")
@RequiredArgsConstructor
public class DevSeedController {

    private final UserRepository userRepo;
    private final BusinessMemberRepository memberRepo;
    private final SupplierPortalUserRepository supplierPortalRepo;
    private final CustomerPortalUserRepository customerPortalRepo;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/seed-users")
    public ApiResponse<Map<String, Object>> seedUsers(@RequestBody Map<String, String> body) {
        UUID businessId = UUID.fromString(body.get("businessId"));
        String password = "password123";

        List<Map<String, Object>> created = new ArrayList<>();
        for (Role role : List.of(Role.MANAGER, Role.INVENTORY_STAFF, Role.CASHIER)) {
            String email = role.name().toLowerCase() + "@test.com";
            UUID userId;

            Optional<User> existing = userRepo.findByEmail(email);
            if (existing.isPresent()) {
                userId = existing.get().getId();
            } else {
                User u = User.builder()
                    .id(UUID.randomUUID())
                    .name(role.name() + " User")
                    .email(email)
                    .passwordHash(passwordEncoder.encode(password))
                    .status("ACTIVE")
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();
                userRepo.save(u);
                userId = u.getId();
            }

            boolean exists = memberRepo.findByBusinessIdAndUserId(businessId, userId).isPresent();
            if (!exists) {
                BusinessMember m = BusinessMember.builder()
                    .id(UUID.randomUUID())
                    .businessId(businessId)
                    .userId(userId)
                    .role(role)
                    .status("ACTIVE")
                    .createdAt(Instant.now())
                    .build();
                memberRepo.save(m);
            }
            created.add(Map.of("email", email, "role", role.name(), "password", password));
        }
        return ApiResponse.ok("Test users created", Map.of("users", created));
    }

    @PostMapping("/seed-portal-users")
    public ApiResponse<Map<String, Object>> seedPortalUsers(@RequestBody Map<String, String> body) {
        UUID businessId = UUID.fromString(body.get("businessId"));
        String password = "password123";

        // Supplier portal user
        String supplierEmail = "supplier@test.com";
        UUID supplierId = UUID.randomUUID();
        if (supplierPortalRepo.findByEmail(supplierEmail).isEmpty()) {
            SupplierPortalUser spu = SupplierPortalUser.builder()
                .id(UUID.randomUUID())
                .businessId(businessId)
                .supplierId(supplierId)
                .name("Test Supplier")
                .email(supplierEmail)
                .passwordHash(passwordEncoder.encode(password))
                .status("ACTIVE")
                .createdAt(Instant.now())
                .build();
            supplierPortalRepo.save(spu);
        }

        // Customer portal user
        String customerEmail = "customer@test.com";
        UUID customerId = UUID.randomUUID();
        if (customerPortalRepo.findByEmail(customerEmail).isEmpty()) {
            CustomerPortalUser cpu = CustomerPortalUser.builder()
                .id(UUID.randomUUID())
                .businessId(businessId)
                .customerId(customerId)
                .name("Test Customer")
                .email(customerEmail)
                .passwordHash(passwordEncoder.encode(password))
                .status("ACTIVE")
                .createdAt(Instant.now())
                .build();
            customerPortalRepo.save(cpu);
        }

        return ApiResponse.ok("Portal users created", Map.of(
            "supplier", Map.of("email", supplierEmail, "password", password, "supplierId", supplierId),
            "customer", Map.of("email", customerEmail, "password", password, "customerId", customerId)
        ));
    }
}