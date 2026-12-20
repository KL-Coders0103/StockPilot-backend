package com.stockpilot.unit.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;
import com.stockpilot.unit.dto.UnitRequest;
import com.stockpilot.unit.dto.UnitResponse;
import com.stockpilot.unit.entity.Unit;
import com.stockpilot.unit.repository.UnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UnitService {

    private final UnitRepository repo;

    private TenantContext ctx() {
        return (TenantContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
    }

    public List<UnitResponse> list() {
        return repo.findByBusinessId(ctx().getBusinessId())
            .stream().map(this::toResponse).toList();
    }

    @Transactional
    @Auditable(entityType = "UNIT", action = "CREATE")
    public UnitResponse create(UnitRequest req) {
        UUID businessId = ctx().getBusinessId();
        if (repo.existsByBusinessIdAndName(businessId, req.name())) {
            throw AppException.conflict("Unit name already exists");
        }
        Unit u = Unit.builder()
            .id(UUID.randomUUID())
            .businessId(businessId)
            .name(req.name())
            .abbreviation(req.abbreviation())
            .status("ACTIVE")
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
        repo.save(u);
        return toResponse(u);
    }

    @Transactional
    @Auditable(entityType = "UNIT", action = "UPDATE")
    public UnitResponse update(UUID id, UnitRequest req) {
        Unit u = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Unit not found"));
        if (req.name() != null) u.setName(req.name());
        if (req.abbreviation() != null) u.setAbbreviation(req.abbreviation());
        u.setUpdatedAt(Instant.now());
        repo.save(u);
        return toResponse(u);
    }

    private UnitResponse toResponse(Unit u) {
        return new UnitResponse(u.getId(), u.getName(), u.getAbbreviation(), u.getStatus());
    }
}