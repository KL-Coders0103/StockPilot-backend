package com.stockpilot.purchase.entity;

import java.math.BigDecimal;
import java.util.UUID;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "purchase_return_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PurchaseReturnItem {
 @Id private UUID id;
 @Column(name = "purchase_return_id") private UUID purchaseReturnId;
 @Column(name = "product_id") private UUID productId;
 @Column(name = "batch_id") private UUID batchId;
 private BigDecimal quantity;
 @Column(name = "unit_cost") private BigDecimal unitCost;
}
