package com.stockpilot.inventory.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Immutable
@Table(name = "inventory")
@IdClass(InventoryId.class)
@Getter
@NoArgsConstructor
public class Inventory {

    @Id
    @Column(name = "business_id")
    private UUID businessId;

    @Id
    @Column(name = "branch_id")
    private UUID branchId;

    @Id
    @Column(name = "product_id")
    private UUID productId;

    @Column(name = "quantity_on_hand")
    private BigDecimal quantityOnHand;

    @Column(name = "reserved_quantity")
    private BigDecimal reservedQuantity;

    @Column(name = "available_quantity")
    private BigDecimal availableQuantity;

    @Column(name = "sellable_quantity")
    private BigDecimal sellableQuantity;

    @Column(name = "inventory_value")
    private BigDecimal inventoryValue;

    @Column(name = "average_cost")
    private BigDecimal averageCost;
}