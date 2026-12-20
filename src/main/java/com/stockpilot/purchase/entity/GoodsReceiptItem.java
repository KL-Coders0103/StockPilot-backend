package com.stockpilot.purchase.entity;

import java.math.BigDecimal;
import java.util.UUID;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "goods_receipt_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GoodsReceiptItem {
 @Id private UUID id;
 @Column(name = "goods_receipt_id") private UUID goodsReceiptId;
 @Column(name = "purchase_order_item_id") private UUID purchaseOrderItemId;
 @Column(name = "product_id") private UUID productId;
 @Column(name = "batch_id") private UUID batchId;
 @Column(name = "received_quantity") private BigDecimal receivedQuantity;
 @Column(name = "unit_cost") private BigDecimal unitCost;
}
