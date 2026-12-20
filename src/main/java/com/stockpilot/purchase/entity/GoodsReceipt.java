package com.stockpilot.purchase.entity;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "goods_receipts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GoodsReceipt {
    @Id private UUID id;
    @Column(name = "business_id") private UUID businessId;
    @Column(name = "branch_id") private UUID branchId;
    @Column(name = "purchase_order_id") private UUID purchaseOrderId;
    @Column(name = "receipt_number") private String receiptNumber;
    @Column(name = "received_date") private LocalDate receivedDate;
    @Column(name = "received_by") private UUID receivedBy;
    private String notes;
    @Column(name = "created_at") private Instant createdAt;
}
