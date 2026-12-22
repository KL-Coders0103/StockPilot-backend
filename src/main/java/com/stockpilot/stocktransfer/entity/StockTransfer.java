package com.stockpilot.stocktransfer.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "stock_transfers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockTransfer {

    @Id
    private UUID id;

    @Column(name = "business_id")
    private UUID businessId;

    @Column(name = "request_id")
    private UUID requestId;

    @Column(name = "source_branch_id")
    private UUID sourceBranchId;

    @Column(name = "destination_branch_id")
    private UUID destinationBranchId;

    private String status;

    private String notes;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "created_at")
    private Instant createdAt;
    
    @Column(
    	    name = "transfer_number",
    	    nullable = false,
    	    length = 50
    	)
    	private String transferNumber;
}