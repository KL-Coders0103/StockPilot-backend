package com.stockpilot.inventory.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "stock_movements")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockMovement {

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

    @Column(name = "movement_type")
    private String movementType;

    @Column(name = "quantity_change",
            precision = 19, scale = 3)
    private BigDecimal quantityChange;

    @Column(name = "quantity_after",
            precision = 19, scale = 3)
    private BigDecimal quantityAfter;

    @Column(name = "unit_cost",
            precision = 19, scale = 6)
    private BigDecimal unitCost;

    private String reason;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "created_at")
    private Instant createdAt;
}