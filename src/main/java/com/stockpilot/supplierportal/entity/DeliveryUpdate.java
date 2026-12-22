package com.stockpilot.supplierportal.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "delivery_updates")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeliveryUpdate {
    @Id private UUID id;
    @Column(name = "business_id", nullable = false) private UUID businessId;
    @Column(name = "purchase_order_id", nullable = false) private UUID purchaseOrderId;
    @Column(name = "supplier_portal_user_id", nullable = false) private UUID supplierPortalUserId;
    @Column(nullable = false) private String message;
    @Column(name = "created_at") private Instant createdAt;
}