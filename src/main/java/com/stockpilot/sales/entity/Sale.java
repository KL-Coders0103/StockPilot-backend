package com.stockpilot.sales.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sales")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Sale {
 @Id private UUID id;
 @Column(name = "business_id") private UUID businessId;
 @Column(name = "branch_id") private UUID branchId;
 @Column(name = "invoice_number") private String invoiceNumber;
 @Column(name = "customer_id") private UUID customerId;
 @Column(name = "customer_name") private String customerName;
 @Column(name = "customer_phone") private String customerPhone;
 private BigDecimal subtotal;
 private BigDecimal discount;
 private BigDecimal tax;
 private BigDecimal total;
 private String status;
 @Column(name = "created_by") private UUID createdBy;
 @Column(name = "created_at") private Instant createdAt;
 @Column(name = "updated_at") private Instant updatedAt;
}
