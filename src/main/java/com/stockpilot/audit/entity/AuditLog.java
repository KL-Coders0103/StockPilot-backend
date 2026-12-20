package com.stockpilot.audit.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditLog {

    @Id private UUID id;
    @Column(name = "business_id", nullable = false) private UUID businessId;
    @Column(name = "actor_id") private UUID actorId;
    @Column(name = "entity_type", nullable = false) private String entityType;
    @Column(name = "entity_id") private UUID entityId;
    @Column(nullable = false) private String action;
    @Column(name = "before_state") private String beforeState;
    @Column(name = "after_state") private String afterState;
    @Column(name = "created_at") private Instant createdAt;
}