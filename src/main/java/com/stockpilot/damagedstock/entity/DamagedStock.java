package com.stockpilot.damagedstock.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "damaged_stock")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DamagedStock {

    @Id
    private UUID id;

    @Column(name = "business_id")
    private UUID businessId;

    @Column(name = "branch_id")
    private UUID branchId;

    @Column(name = "product_id")
    private UUID productId;

    @Column(name = "batch_id")
    private UUID batchId;

    @Column(name = "request_id")
    private UUID requestId;

    @Column(name = "movement_id")
    private UUID movementId;

    @Column(precision = 19, scale = 3)
    private BigDecimal quantity;

    @Column(name = "unit_cost",
            precision = 19, scale = 6)
    private BigDecimal unitCost;

    @Column(name = "loss_amount",
            precision = 38, scale = 9)
    private BigDecimal lossAmount;

    private String reason;

    @Column(name = "recorded_by")
    private UUID recordedBy;

    @Column(name = "created_at")
    private Instant createdAt;
}