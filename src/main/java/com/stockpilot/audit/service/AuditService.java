package com.stockpilot.audit.service;

import com.stockpilot.audit.dto.AuditLogResponse;
import com.stockpilot.audit.entity.AuditLog;
import com.stockpilot.audit.repository.AuditLogRepository;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository repo;

    private TenantContext ctx() {
        return (TenantContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
    }

    public Page<AuditLogResponse> list(Pageable pageable) {
        return repo.findByBusinessId(ctx().getBusinessId(), pageable)
            .map(this::toResponse);
    }

    public Page<AuditLogResponse> listByEntityType(String entityType, Pageable pageable) {
        return repo.findByBusinessIdAndEntityType(
                ctx().getBusinessId(), entityType, pageable)
            .map(this::toResponse);
    }

    public AuditLogResponse get(UUID id) {
        AuditLog log = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Audit log not found"));
        return toResponse(log);
    }

    /**
     * Record an audit log — called by other services after sensitive actions.
     * In production, called via Spring AOP or directly in service methods.
     */
    public void record(UUID businessId, UUID actorId, String entityType,
                       UUID entityId, String action,
                       String beforeState, String afterState) {
        AuditLog log = AuditLog.builder()
            .id(UUID.randomUUID())
            .businessId(businessId)
            .actorId(actorId)
            .entityType(entityType)
            .entityId(entityId)
            .action(action)
            .beforeState(beforeState)
            .afterState(afterState)
            .createdAt(Instant.now())
            .build();
        repo.save(log);
    }

    private AuditLogResponse toResponse(AuditLog log) {
        return new AuditLogResponse(
            log.getId(), log.getActorId(), log.getEntityType(), log.getEntityId(),
            log.getAction(), log.getBeforeState(), log.getAfterState(),
            log.getCreatedAt()
        );
    }
}