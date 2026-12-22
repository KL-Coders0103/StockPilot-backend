package com.stockpilot.stockcount.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "stock_counts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockCount {

    @Id
    private UUID id;

    @Column(name = "business_id", nullable = false)
    private UUID businessId;

    @Column(name = "branch_id", nullable = false)
    private UUID branchId;

    private String status;

    private String notes;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "reconciled_by")
    private UUID reconciledBy;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "reconciled_at")
    private Instant reconciledAt;
    
    @Column(
    	    name = "count_number",
    	    nullable = false,
    	    length = 50
    	)
    	private String countNumber;
}