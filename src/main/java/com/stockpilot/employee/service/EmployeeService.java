package com.stockpilot.employee.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.business.entity.BusinessMember;
import com.stockpilot.business.repository.BusinessMemberRepository;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.Role;
import com.stockpilot.common.security.TenantContext;
import com.stockpilot.employee.dto.*;
import com.stockpilot.employee.entity.EmployeeBranch;
import com.stockpilot.employee.repository.EmployeeBranchRepository;
import com.stockpilot.user.entity.User;
import com.stockpilot.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final UserRepository userRepo;
    private final BusinessMemberRepository memberRepo;
    private final EmployeeBranchRepository ebRepo;
    private final PasswordEncoder passwordEncoder;

    private TenantContext ctx() {
        return (TenantContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
    }

    public List<EmployeeResponse> list() {
        UUID businessId = ctx().getBusinessId();
        return memberRepo.findByBusinessId(businessId)
            .stream()
            .map(m -> {
                User u = userRepo.findById(m.getUserId()).orElse(null);
                if (u == null) return null;
                List<UUID> branchIds = ebRepo
                    .findByBusinessIdAndMemberId(businessId, m.getId())
                    .stream().map(EmployeeBranch::getBranchId).toList();
                return new EmployeeResponse(
                    u.getId(), m.getId(), u.getName(), u.getEmail(), u.getPhone(),
                    m.getRole().name(), m.getStatus(), branchIds);
            })
            .filter(java.util.Objects::nonNull)
            .toList();
    }

    @Transactional
    @Auditable(entityType = "EMPLOYEE", action = "CREATE")
    public EmployeeResponse create(CreateEmployeeRequest req) {
        UUID businessId = ctx().getBusinessId();
        if (userRepo.existsByEmail(req.email())) {
            throw AppException.conflict("Email already in use");
        }
        Instant now = Instant.now();

        User u = User.builder()
            .id(UUID.randomUUID())
            .name(req.name())
            .email(req.email())
            .passwordHash(passwordEncoder.encode(req.password()))
            .status("ACTIVE")
            .createdAt(now)
            .updatedAt(now)
            .build();
        userRepo.save(u);

        BusinessMember m = BusinessMember.builder()
            .id(UUID.randomUUID())
            .businessId(businessId)
            .userId(u.getId())
            .role(req.role())
            .status("ACTIVE")
            .createdAt(now)
            .build();
        memberRepo.save(m);

        assignBranches(businessId, m.getId(), req.branchIds());
        return toResponse(u, m);
    }

    @Transactional
    @Auditable(entityType = "EMPLOYEE", action = "UPDATE")
    public EmployeeResponse update(UUID memberId, UpdateEmployeeRequest req) {
        UUID businessId = ctx().getBusinessId();
        BusinessMember m = memberRepo.findById(memberId)
            .filter(x -> x.getBusinessId().equals(businessId))
            .orElseThrow(() -> AppException.notFound("Employee not found"));
        User u = userRepo.findById(m.getUserId())
            .orElseThrow(() -> AppException.notFound("User not found"));

        if (req.name() != null) u.setName(req.name());
        if (req.phone() != null) u.setPhone(req.phone());
        u.setUpdatedAt(Instant.now());
        userRepo.save(u);

        if (req.branchIds() != null) {
            ebRepo.deleteByBusinessIdAndMemberId(businessId, memberId);
            assignBranches(businessId, memberId, req.branchIds());
        }
        return toResponse(u, m);
    }

    @Transactional
    @Auditable(entityType = "EMPLOYEE", action = "CHANGE_ROLE")
    public EmployeeResponse changeRole(UUID memberId, Role role) {
        UUID businessId = ctx().getBusinessId();
        BusinessMember m = memberRepo.findById(memberId)
            .filter(x -> x.getBusinessId().equals(businessId))
            .orElseThrow(() -> AppException.notFound("Employee not found"));
        if (m.getRole() == Role.OWNER) {
            throw AppException.badRequest("Cannot change owner role");
        }
        m.setRole(role);
        memberRepo.save(m);
        return toResponse(userRepo.findById(m.getUserId()).orElseThrow(), m);
    }

    @Transactional
    @Auditable(entityType = "EMPLOYEE", action = "CHANGE_STATUS")
    public EmployeeResponse changeStatus(UUID memberId, String status) {
        UUID businessId = ctx().getBusinessId();
        BusinessMember m = memberRepo.findById(memberId)
            .filter(x -> x.getBusinessId().equals(businessId))
            .orElseThrow(() -> AppException.notFound("Employee not found"));
        if (!status.equals("ACTIVE") && !status.equals("INACTIVE")) {
            throw AppException.badRequest("Invalid status");
        }
        m.setStatus(status);
        memberRepo.save(m);
        return toResponse(userRepo.findById(m.getUserId()).orElseThrow(), m);
    }

    private void assignBranches(UUID businessId, UUID memberId, List<UUID> branchIds) {
        if (branchIds == null) return;
        for (UUID bid : branchIds) {
            EmployeeBranch eb = EmployeeBranch.builder()
                .id(UUID.randomUUID())
                .businessId(businessId)
                .memberId(memberId)
                .branchId(bid)
                .createdAt(Instant.now())
                .build();
            ebRepo.save(eb);
        }
    }

    private EmployeeResponse toResponse(User u, BusinessMember m) {
        UUID businessId = m.getBusinessId();
        List<UUID> branchIds = ebRepo
            .findByBusinessIdAndMemberId(businessId, m.getId())
            .stream().map(EmployeeBranch::getBranchId).toList();
        return new EmployeeResponse(
            u.getId(), m.getId(), u.getName(), u.getEmail(), u.getPhone(),
            m.getRole().name(), m.getStatus(), branchIds);
    }
}