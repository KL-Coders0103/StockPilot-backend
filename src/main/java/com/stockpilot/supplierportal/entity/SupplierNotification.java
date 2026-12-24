package com.stockpilot.supplierportal.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "supplier_notifications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SupplierNotification {

    @Id
    private UUID id;

    @Column(name = "business_id", nullable = false)
    private UUID businessId;

    @Column(name = "supplier_portal_user_id", nullable = false)
    private UUID supplierPortalUserId;

    @Column(name = "purchase_order_id")
    private UUID purchaseOrderId;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String message;

    @Column(name = "is_read")
    private boolean read;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "read_at")
    private Instant readAt;
}