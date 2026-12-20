package com.stockpilot.sales.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {
 @Id private UUID id;
 @Column(name = "sale_id") private UUID saleId;
 private String method;
 private String status;
 private BigDecimal amount;
 @Column(name = "gateway_reference") private String gatewayReference;
 @Column(name = "created_at") private Instant createdAt;
}