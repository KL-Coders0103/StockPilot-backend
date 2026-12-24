package com.stockpilot.supplierportal.dto;

import java.time.Instant;
import java.util.UUID;

public record SupplierNotificationResponse(
    UUID id,
    UUID purchaseOrderId,
    String type,
    String title,
    String message,
    boolean read,
    Instant createdAt
) {}