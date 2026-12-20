package com.stockpilot.branch.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.branch.dto.*;
import com.stockpilot.branch.entity.Branch;
import com.stockpilot.branch.repository.BranchRepository;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository repo;

    private TenantContext ctx() {
        return (TenantContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
    }

    public List<BranchResponse> list() {
        return repo.findByBusinessId(ctx().getBusinessId())
            .stream().map(this::toResponse).toList();
    }

    public BranchResponse get(UUID id) {
        Branch b = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Branch not found"));
        return toResponse(b);
    }

    @Transactional
    @Auditable(entityType = "BRANCH", action = "CREATE")
    public BranchResponse create(CreateBranchRequest req) {
        Branch b = Branch.builder()
            .id(UUID.randomUUID())
            .businessId(ctx().getBusinessId())
            .name(req.name())
            .code(req.code())
            .address(req.address())
            .phone(req.phone())
            .status("ACTIVE")
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
        repo.save(b);
        return toResponse(b);
    }

    @Transactional
    @Auditable(entityType = "BRANCH", action = "UPDATE")
    public BranchResponse update(UUID id, UpdateBranchRequest req) {
        Branch b = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Branch not found"));
        if (req.name() != null) b.setName(req.name());
        if (req.code() != null) b.setCode(req.code());
        if (req.address() != null) b.setAddress(req.address());
        if (req.phone() != null) b.setPhone(req.phone());
        b.setUpdatedAt(Instant.now());
        repo.save(b);
        return toResponse(b);
    }

    @Transactional
    @Auditable(entityType = "BRANCH", action = "SET_STATUS")
    public BranchResponse setStatus(UUID id, String status) {
        Branch b = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Branch not found"));
        if (!status.equals("ACTIVE") && !status.equals("INACTIVE")) {
            throw AppException.badRequest("Invalid status");
        }
        b.setStatus(status);
        b.setUpdatedAt(Instant.now());
        repo.save(b);
        return toResponse(b);
    }

    private BranchResponse toResponse(Branch b) {
        return new BranchResponse(b.getId(), b.getName(), b.getCode(),
            b.getAddress(), b.getPhone(), b.getStatus());
    }
}