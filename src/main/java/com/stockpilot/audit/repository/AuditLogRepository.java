package com.stockpilot.audit.repository;

import com.stockpilot.audit.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    Page<AuditLog> findByBusinessId(UUID businessId, Pageable pageable);
    Optional<AuditLog> findByIdAndBusinessId(UUID id, UUID businessId);
    Page<AuditLog> findByBusinessIdAndEntityType(
            UUID businessId, String entityType, Pageable pageable);
}