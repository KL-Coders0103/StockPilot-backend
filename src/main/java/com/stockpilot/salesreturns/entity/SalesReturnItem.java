package com.stockpilot.salesreturns.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sales_return_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalesReturnItem {
 @Id private UUID id;
 @Column(name = "sales_return_id") private UUID salesReturnId;
 @Column(name = "sale_item_id") private UUID saleItemId;
 @Column(name = "product_id") private UUID productId;
 @Column(name = "batch_id") private UUID batchId;
 private BigDecimal quantity;
 @Column(name = "unit_price") private BigDecimal unitPrice;
 private String disposition;
}
