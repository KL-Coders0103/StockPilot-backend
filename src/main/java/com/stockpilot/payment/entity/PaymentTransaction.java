package com.stockpilot.payment.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "payment_transactions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentTransaction {
 @Id private UUID id;
 @Column(name = "business_id") private UUID businessId;
 @Column(name = "sale_id") private UUID saleId;
 private String provider;
 @Column(name = "provider_txn_id") private String providerTxnId;
 private BigDecimal amount;
 private String status;
 @Column(name = "idempotency_key") private String idempotencyKey;
 @Column(name = "created_at") private Instant createdAt;
 @Column(name = "updated_at") private Instant updatedAt;
}
