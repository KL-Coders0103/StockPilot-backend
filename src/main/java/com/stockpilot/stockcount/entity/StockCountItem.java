package com.stockpilot.stockcount.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "stock_count_items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockCountItem {

    @Id
    private UUID id;

    @Column(name = "count_id")
    private UUID countId;

    @Column(name = "business_id")
    private UUID businessId;

    @Column(name = "branch_id")
    private UUID branchId;

    @Column(name = "product_id")
    private UUID productId;

    @Column(name = "batch_id")
    private UUID batchId;

    @Column(name = "system_quantity",
            precision = 19, scale = 3)
    private BigDecimal systemQuantity;

    @Column(name = "counted_quantity",
            precision = 19, scale = 3)
    private BigDecimal countedQuantity;

    @Column(name = "adjustment_cost",
            precision = 19, scale = 6)
    private BigDecimal adjustmentCost;

    @Column(name = "snapshot_updated_at")
    private Instant snapshotUpdatedAt;
}