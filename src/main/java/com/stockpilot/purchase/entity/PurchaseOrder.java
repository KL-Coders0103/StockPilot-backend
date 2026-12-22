package com.stockpilot.purchase.entity;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "purchase_orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PurchaseOrder {
 @Id private UUID id;
 @Column(name = "business_id") private UUID businessId;
 @Column(name = "branch_id") private UUID branchId;
 @Column(name = "supplier_id") private UUID supplierId;
 @Column(name = "order_number") private String orderNumber;
 private String status;
 @Column(name = "order_date") private LocalDate orderDate;
 @Column(name = "expected_delivery") private LocalDate expectedDelivery;
 private String notes;
 @Column(name = "acknowledged_at") private Instant acknowledgedAt;
 @Column(name = "acknowledged_by") private UUID acknowledgedBy;
 @Column(name = "created_by") private UUID createdBy;
 @Column(name = "created_at") private Instant createdAt;
 @Column(name = "updated_at") private Instant updatedAt;
}
