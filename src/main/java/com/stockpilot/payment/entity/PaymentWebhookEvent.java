package com.stockpilot.payment.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "payment_webhook_events")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentWebhookEvent {
 @Id private UUID id;
 @Column(name = "business_id") private UUID businessId;
 private String provider;
 @Column(name = "provider_event_id") private String providerEventId;
 @Column(name = "event_type") private String eventType;
 private String payload;
 private Boolean processed;
 @Column(name = "received_at") private Instant receivedAt;
}
