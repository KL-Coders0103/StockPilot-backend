package com.stockpilot.stocktransfer.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "stock_transfer_items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockTransferItem {

    @Id
    private UUID id;

    @Column(name = "transfer_id")
    private UUID transferId;

    @Column(name = "business_id")
    private UUID businessId;

    @Column(name = "source_branch_id")
    private UUID sourceBranchId;

    @Column(name = "destination_branch_id")
    private UUID destinationBranchId;

    @Column(name = "product_id")
    private UUID productId;

    @Column(name = "source_batch_id")
    private UUID sourceBatchId;

    @Column(name = "destination_batch_id")
    private UUID destinationBatchId;

    @Column(precision = 19, scale = 3)
    private BigDecimal quantity;

    @Column(name = "unit_cost",
            precision = 19, scale = 6)
    private BigDecimal unitCost;

    @Column(name = "outgoing_movement_id")
    private UUID outgoingMovementId;

    @Column(name = "incoming_movement_id")
    private UUID incomingMovementId;
}