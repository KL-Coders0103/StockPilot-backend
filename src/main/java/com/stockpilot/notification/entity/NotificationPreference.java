package com.stockpilot.notification.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_preferences")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationPreference {

    @Id
    private UUID id;

    @Column(name = "business_id")
    private UUID businessId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "low_stock_enabled")
    private boolean lowStockEnabled;

    @Column(name = "expiry_enabled")
    private boolean expiryEnabled;

    @Column(
        name = "low_stock_threshold",
        precision = 19,
        scale = 3
    )
    private BigDecimal lowStockThreshold;

    @Column(name = "expiry_days")
    private int expiryDays;

    @Column(name = "updated_at")
    private Instant updatedAt;
}