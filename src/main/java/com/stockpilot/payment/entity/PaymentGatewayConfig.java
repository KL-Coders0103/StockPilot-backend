package com.stockpilot.payment.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "payment_gateway_configs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentGatewayConfig {
    @Id private UUID id;
    @Column(name = "business_id") private UUID businessId;
    private String provider;
    @Column(name = "api_key_ref") private String apiKeyRef;
    @Column(name = "webhook_secret_ref") private String webhookSecretRef;
    @Column(name = "is_active") private Boolean isActive;
    @Column(name = "created_at") private Instant createdAt;
    @Column(name = "updated_at") private Instant updatedAt;
}
