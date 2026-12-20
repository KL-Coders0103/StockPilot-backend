package com.stockpilot.purchase.entity;

import java.math.BigDecimal;
import java.util.UUID;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "purchase_order_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PurchaseOrderItem {
    @Id private UUID id;
    @Column(name = "purchase_order_id") private UUID purchaseOrderId;
    @Column(name = "product_id") private UUID productId;
    @Column(name = "ordered_quantity") private BigDecimal orderedQuantity;
    @Column(name = "received_quantity") private BigDecimal receivedQuantity;
    @Column(name = "unit_price") private BigDecimal unitPrice;
}
