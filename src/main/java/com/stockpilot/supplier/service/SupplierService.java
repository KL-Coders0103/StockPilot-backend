package com.stockpilot.supplier.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;
import com.stockpilot.supplier.dto.*;
import com.stockpilot.supplier.entity.Supplier;
import com.stockpilot.supplier.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository repo;

    private TenantContext ctx() {
        return (TenantContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
    }

    public Page<SupplierResponse> list(Pageable pageable) {
        return repo.findByBusinessId(ctx().getBusinessId(), pageable)
            .map(SupplierResponse::from);
    }

    public SupplierResponse get(UUID id) {
        Supplier s = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Supplier not found"));
        return SupplierResponse.from(s);
    }

    @Transactional
    @Auditable(entityType = "SUPPLIER", action = "CREATE")
    public SupplierResponse create(CreateSupplierRequest req) {
        UUID businessId = ctx().getBusinessId();
        if (repo.existsByBusinessIdAndName(businessId, req.name())) {
            throw AppException.conflict("Supplier name already exists");
        }
        Supplier s = Supplier.builder()
            .id(UUID.randomUUID())
            .businessId(businessId)
            .name(req.name())
            .contactPerson(req.contactPerson())
            .phone(req.phone())
            .email(req.email())
            .address(req.address())
            .portalEnabled(false)
            .status("ACTIVE")
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
        repo.save(s);
        return SupplierResponse.from(s);
    }

    @Transactional
    @Auditable(entityType = "SUPPLIER", action = "UPDATE")
    public SupplierResponse update(UUID id, UpdateSupplierRequest req) {
        Supplier s = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Supplier not found"));

        if (req.name() != null) {
            if (!req.name().equals(s.getName())
                && repo.existsByBusinessIdAndName(ctx().getBusinessId(), req.name())) {
                throw AppException.conflict("Supplier name already exists");
            }
            s.setName(req.name());
        }
        if (req.contactPerson() != null) s.setContactPerson(req.contactPerson());
        if (req.phone() != null) s.setPhone(req.phone());
        if (req.email() != null) s.setEmail(req.email());
        if (req.address() != null) s.setAddress(req.address());

        s.setUpdatedAt(Instant.now());
        repo.save(s);
        return SupplierResponse.from(s);
    }

    @Transactional
    @Auditable(entityType = "SUPPLIER", action = "SET_STATUS")
    public SupplierResponse setStatus(UUID id, String status) {
        if (!status.equals("ACTIVE") && !status.equals("INACTIVE")) {
            throw AppException.badRequest("Invalid status");
        }
        Supplier s = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Supplier not found"));
        s.setStatus(status);
        s.setUpdatedAt(Instant.now());
        repo.save(s);
        return SupplierResponse.from(s);
    }

    @Transactional
    @Auditable(entityType = "SUPPLIER", action = "INVITE_TO_PORTAL")
    public SupplierResponse inviteToPortal(UUID id) {
        Supplier s = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Supplier not found"));
        s.setPortalEnabled(true);
        s.setUpdatedAt(Instant.now());
        repo.save(s);
        return SupplierResponse.from(s);
    }

    @Transactional
    @Auditable(entityType = "SUPPLIER", action = "REVOKE_PORTAL")
    public SupplierResponse revokePortal(UUID id) {
        Supplier s = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Supplier not found"));
        s.setPortalEnabled(false);
        s.setUpdatedAt(Instant.now());
        repo.save(s);
        return SupplierResponse.from(s);
    }

    public Page<SupplierResponse> search(String q, Pageable pageable) {
        return repo.search(ctx().getBusinessId(), q, pageable)
            .map(SupplierResponse::from);
    }
}