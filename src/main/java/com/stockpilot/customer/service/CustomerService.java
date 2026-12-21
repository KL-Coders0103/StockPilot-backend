package com.stockpilot.customer.service;

import com.stockpilot.customer.dto.*;
import com.stockpilot.customer.entity.Customer;
import com.stockpilot.customer.repository.CustomerRepository;

import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    private final PasswordEncoder passwordEncoder;

    private final JdbcTemplate jdbcTemplate;

    // GET TENANT CONTEXT

    private TenantContext ctx() {

        var authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getDetails()
                        instanceof TenantContext context)
                || context.getBusinessId() == null) {

            throw new AccessDeniedException(
                    "Business authentication required"
            );
        }

        return context;
    }

    // FIND CUSTOMER

    private Customer findCustomer(
            UUID id, UUID businessId) {

        return customerRepository
                .findByIdAndBusinessId(id, businessId)
                .orElseThrow(() ->
                        AppException.notFound(
                                "Customer not found"));
    }

    private Customer findForUpdate(
            UUID id, UUID businessId) {

        return customerRepository
                .findForUpdate(id, businessId)
                .orElseThrow(() ->
                        AppException.notFound(
                                "Customer not found"));
    }

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            return null;
        }

        return email.trim()
                .toLowerCase(Locale.ROOT);
    }

    // CREATE CUSTOMER

    @Transactional
    public CustomerResponse create(
            CustomerRequest request) {

        UUID businessId = ctx().getBusinessId();

        Instant now = Instant.now();

        Customer customer = Customer.builder()

                .id(UUID.randomUUID())

                .businessId(businessId)

                .name(request.name().trim())

                .phone(request.phone())

                .email(normalizeEmail(request.email()))

                .address(request.address())

                .portalEnabled(false)

                .status("ACTIVE")

                .createdAt(now)

                .updatedAt(now)

                .build();

        return CustomerResponse.from(
                customerRepository.save(customer)
        );
    }

    // GET ALL CUSTOMERS

    @Transactional(readOnly = true)
    public List<CustomerResponse> list() {

        UUID businessId = ctx().getBusinessId();

        return customerRepository
                .findByBusinessIdOrderByCreatedAtDesc(
                        businessId)
                .stream()
                .map(CustomerResponse::from)
                .toList();
    }

    // GET CUSTOMER BY ID

    @Transactional(readOnly = true)
    public CustomerResponse get(UUID id) {

        return CustomerResponse.from(
                findCustomer(id, ctx().getBusinessId())
        );
    }

    // UPDATE CUSTOMER

    @Transactional
    public CustomerResponse update(
            UUID id,
            UpdateCustomerRequest request) {

        UUID businessId = ctx().getBusinessId();

        Customer customer =
                findForUpdate(id, businessId);

        if (request.name() != null) {

            if (request.name().isBlank()) {

                throw AppException.badRequest(
                        "Customer name cannot be blank"
                );
            }

            customer.setName(request.name().trim());
        }

        if (request.phone() != null) {

            customer.setPhone(request.phone());
        }

        if (request.email() != null) {

            customer.setEmail(
                    normalizeEmail(request.email())
            );
        }

        if (request.address() != null) {

            customer.setAddress(request.address());
        }

        if (request.status() != null) {

            if (!"ACTIVE".equals(request.status())
                    && !"INACTIVE".equals(request.status())) {

                throw AppException.badRequest(
                        "Invalid customer status"
                );
            }

            customer.setStatus(request.status());

            if ("INACTIVE".equals(request.status())) {

                disablePortal(customer);
            }
        }

        customer.setUpdatedAt(Instant.now());

        return CustomerResponse.from(
                customerRepository.save(customer)
        );
    }

    // SEARCH CUSTOMERS

    @Transactional(readOnly = true)
    public List<CustomerResponse> search(
            String keyword) {

        UUID businessId = ctx().getBusinessId();

        if (keyword == null || keyword.isBlank()) {

            return list();
        }

        return customerRepository
                .search(businessId, keyword.trim())
                .stream()
                .map(CustomerResponse::from)
                .toList();
    }

    // CUSTOMER SALES HISTORY

    @Transactional(readOnly = true)
    public List<CustomerSaleResponse> sales(UUID id) {

        TenantContext context = ctx();

        UUID businessId = context.getBusinessId();

        findCustomer(id, businessId);

        boolean owner =
                "OWNER".equals(context.getRole().name());

        return jdbcTemplate.query("""
                SELECT
                    s.id,
                    s.branch_id,
                    s.invoice_number,
                    s.subtotal,
                    s.discount,
                    s.tax,
                    s.total,
                    s.status,
                    s.created_at

                FROM sales s

                WHERE s.business_id = ?
                AND s.customer_id = ?

                AND (
                    ? = TRUE

                    OR EXISTS (
                        SELECT 1

                        FROM employee_branches eb

                        JOIN business_members bm
                            ON bm.id = eb.member_id
                            AND bm.business_id = eb.business_id

                        WHERE eb.business_id = s.business_id
                        AND eb.branch_id = s.branch_id
                        AND bm.user_id = ?
                        AND bm.status = 'ACTIVE'
                    )
                )

                ORDER BY s.created_at DESC
                """,

                (rs, rowNum) -> new CustomerSaleResponse(

                        rs.getObject("id", UUID.class),

                        rs.getObject("branch_id", UUID.class),

                        rs.getString("invoice_number"),

                        rs.getBigDecimal("subtotal"),

                        rs.getBigDecimal("discount"),

                        rs.getBigDecimal("tax"),

                        rs.getBigDecimal("total"),

                        rs.getString("status"),

                        rs.getObject(
                                "created_at",
                                OffsetDateTime.class)
                ),

                businessId,

                id,

                owner,

                context.getUserId()
        );
    }

    // PROVISION CUSTOMER PORTAL ACCOUNT

    @Transactional
    public CustomerResponse inviteToPortal(
            UUID id,
            CustomerPortalInviteRequest request) {

        UUID businessId = ctx().getBusinessId();

        Customer customer =
                findForUpdate(id, businessId);

        if (!"ACTIVE".equals(customer.getStatus())) {

            throw AppException.badRequest(
                    "Inactive customer cannot access portal"
            );
        }

        if (customer.isPortalEnabled()) {

            throw AppException.conflict(
                    "Customer portal is already enabled"
            );
        }

        String email = normalizeEmail(request.email());

        if (email == null) {

            throw AppException.badRequest(
                    "Portal email is required"
            );
        }

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw AppException.badRequest(
                    "Password exceeds supported length"
            );
        }

        String passwordHash =
                passwordEncoder.encode(request.password());

        try {

            jdbcTemplate.update("""
                    INSERT INTO customer_portal_users (
                        id,
                        business_id,
                        customer_id,
                        name,
                        email,
                        password_hash,
                        status
                    )

                    VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE')

                    ON CONFLICT (business_id, customer_id)

                    DO UPDATE SET
                        name = EXCLUDED.name,
                        email = EXCLUDED.email,
                        password_hash = EXCLUDED.password_hash,
                        status = 'ACTIVE'
                    """,

                    UUID.randomUUID(),

                    businessId,

                    customer.getId(),

                    customer.getName(),

                    email,

                    passwordHash
            );

        } catch (DataIntegrityViolationException exception) {

            throw AppException.conflict(
                    "Portal account could not be created; "
                    + "check whether the email is already used"
            );
        }

        customer.setPortalEnabled(true);

        customer.setUpdatedAt(Instant.now());

        return CustomerResponse.from(
                customerRepository.save(customer)
        );
    }

    // DISABLE CUSTOMER PORTAL

    private void disablePortal(Customer customer) {

        jdbcTemplate.update("""
                UPDATE customer_portal_users

                SET status = 'INACTIVE'

                WHERE business_id = ?

                AND customer_id = ?
                """,

                customer.getBusinessId(),

                customer.getId()
        );

        customer.setPortalEnabled(false);
    }

    // REVOKE CUSTOMER PORTAL ACCESS

    @Transactional
    public CustomerResponse revokePortal(UUID id) {

        UUID businessId = ctx().getBusinessId();

        Customer customer =
                findForUpdate(id, businessId);

        disablePortal(customer);

        customer.setUpdatedAt(Instant.now());

        return CustomerResponse.from(
                customerRepository.save(customer)
        );
    }
}