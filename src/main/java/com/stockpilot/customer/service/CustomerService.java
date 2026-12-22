package com.stockpilot.customer.service;

import com.stockpilot.audit.service.AuditService;
import com.stockpilot.business.entity.BusinessMember;
import com.stockpilot.business.repository.BusinessMemberRepository;

import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.Role;
import com.stockpilot.common.security.TenantContext;

import com.stockpilot.customer.dto.*;
import com.stockpilot.customer.entity.Customer;
import com.stockpilot.customer.mapper.CustomerMapper;
import com.stockpilot.customer.repository.CustomerRepository;

import com.stockpilot.sales.repository.SaleRepository;
import com.stockpilot.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;

    private final SaleRepository saleRepository;

    private final BusinessMemberRepository memberRepository;

    private final UserRepository userRepository;

    private final AuditService auditService;

    // BUSINESS AND ROLE VALIDATION

    private BusinessMember requireMember(boolean write) {

        var authentication = SecurityContextHolder
                .getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getDetails()
                        instanceof TenantContext context)) {

            throw AppException.unauthorized(
                    "Business authentication required");
        }

        BusinessMember member = memberRepository
                .findByBusinessIdAndUserId(
                        context.getBusinessId(),
                        context.getUserId())
                .orElseThrow(() ->
                        AppException.forbidden(
                                "Business membership required"));

        boolean activeUser = userRepository
                .findById(context.getUserId())
                .map(user ->
                        "ACTIVE".equals(user.getStatus()))
                .orElse(false);

        if (!"ACTIVE".equals(member.getStatus())
                || !activeUser) {

            throw AppException.forbidden(
                    "Inactive user or membership");
        }

        Role role = member.getRole();

        if (role == Role.OWNER || role == Role.MANAGER) {
            return member;
        }

        if (!write && role == Role.CASHIER) {
            return member;
        }

        throw AppException.forbidden(
                "Customer access denied");
    }

    private Customer findCustomer(
            UUID id, UUID businessId) {

        return repository
                .findByIdAndBusinessId(id, businessId)
                .orElseThrow(() ->
                        AppException.notFound(
                                "Customer not found"));
    }

    private Pageable pagination(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw AppException.badRequest(
                    "Invalid pagination");
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.asc("id")
                )
        );
    }

    private String normalize(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    // CREATE CUSTOMER

    @Transactional
    public CustomerResponse create(
            CreateCustomerRequest request) {

        BusinessMember member = requireMember(true);

        if (request.name() == null
                || request.name().isBlank()) {

            throw AppException.badRequest(
                    "Customer name is required");
        }

        Instant now = Instant.now();

        Customer customer = Customer.builder()
                .id(UUID.randomUUID())
                .businessId(member.getBusinessId())
                .name(request.name().trim())
                .phone(normalize(request.phone()))
                .email(normalize(request.email()))
                .address(normalize(request.address()))
                .status("ACTIVE")
                .createdAt(now)
                .updatedAt(now)
                .build();

        repository.save(customer);

        auditService.record(
                member.getBusinessId(),
                member.getUserId(),
                "CUSTOMER",
                customer.getId(),
                "CREATE",
                null,
                "status=ACTIVE"
        );

        return CustomerMapper.toResponse(customer);
    }

    // LIST AND SEARCH CUSTOMERS

    @Transactional(readOnly = true)
    public Page<CustomerResponse> list(
            String search,
            int page,
            int size) {

        BusinessMember member = requireMember(false);

        Pageable pageable = pagination(page, size);

        if (search == null || search.isBlank()) {

            return repository
                    .findByBusinessId(
                            member.getBusinessId(),
                            pageable)
                    .map(CustomerMapper::toResponse);
        }

        return repository
                .search(
                        member.getBusinessId(),
                        search.trim(),
                        pageable)
                .map(CustomerMapper::toResponse);
    }

    // GET CUSTOMER DETAILS

    @Transactional(readOnly = true)
    public CustomerResponse get(UUID id) {

        BusinessMember member = requireMember(false);

        Customer customer = findCustomer(
                id, member.getBusinessId());

        return CustomerMapper.toResponse(customer);
    }

    // UPDATE CUSTOMER

    @Transactional
    public CustomerResponse update(
            UUID id,
            UpdateCustomerRequest request) {

        BusinessMember member = requireMember(true);

        Customer customer = findCustomer(
                id, member.getBusinessId());

        String previousStatus = customer.getStatus();

        if (request.name() != null) {

            if (request.name().isBlank()) {
                throw AppException.badRequest(
                        "Customer name cannot be blank");
            }

            customer.setName(request.name().trim());
        }

        if (request.phone() != null) {
            customer.setPhone(normalize(request.phone()));
        }

        if (request.email() != null) {
            customer.setEmail(normalize(request.email()));
        }

        if (request.address() != null) {
            customer.setAddress(normalize(request.address()));
        }

        if (request.status() != null) {

            if (!"ACTIVE".equals(request.status())
                    && !"INACTIVE".equals(request.status())) {

                throw AppException.badRequest(
                        "Invalid customer status");
            }

            customer.setStatus(request.status());
        }

        customer.setUpdatedAt(Instant.now());

        repository.save(customer);

        auditService.record(
                member.getBusinessId(),
                member.getUserId(),
                "CUSTOMER",
                customer.getId(),
                "UPDATE",
                "status=" + previousStatus,
                "status=" + customer.getStatus()
        );

        return CustomerMapper.toResponse(customer);
    }

    // CUSTOMER-WISE PURCHASE HISTORY

    @Transactional(readOnly = true)
    public Page<CustomerSaleResponse> sales(
            UUID customerId,
            int page,
            int size) {

        BusinessMember member = requireMember(false);

        findCustomer(
                customerId,
                member.getBusinessId());

        return saleRepository.findCustomerHistory(
                member.getBusinessId(),
                customerId,
                member.getId(),
                member.getUserId(),
                member.getRole() == Role.OWNER,
                member.getRole() == Role.CASHIER,
                pagination(page, size)
        ).map(CustomerMapper::toSaleResponse);
    }
}