package com.stockpilot.sales.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sale_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SaleItem {
 @Id private UUID id;
 @Column(name = "sale_id") private UUID saleId;
 @Column(name = "product_id") private UUID productId;
 private BigDecimal quantity;
 @Column(name = "unit_price") private BigDecimal unitPrice;
 @Column(name = "line_total") private BigDecimal lineTotal;
 @Column(name = "unit_cost") private BigDecimal unitCost;
}
