package com.stockpilot.product.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {
    @Id private UUID id;
    @Column(name = "business_id") private UUID businessId;
    @Column(name = "category_id") private UUID categoryId;
    @Column(name = "unit_id") private UUID unitId;
    private String name;
    private String sku;
    private String barcode;
    @Column(name = "purchase_price") private BigDecimal purchasePrice;
    @Column(name = "selling_price") private BigDecimal sellingPrice;
    @Column(name = "currency_code") private String currencyCode;
    @Column(name = "reorder_level") private BigDecimal reorderLevel;
    @Column(name = "hsn_code") private String hsnCode;
    private String status;
    @Column(name = "created_at") private Instant createdAt;
    @Column(name = "updated_at") private Instant updatedAt;
}