package com.stockpilot.audit.dto;

import java.time.Instant;
import java.util.UUID;

public record AuditLogResponse(
	    UUID id, UUID actorId, String entityType, UUID entityId,
	    String action, String beforeState, String afterState, Instant createdAt
	) {}