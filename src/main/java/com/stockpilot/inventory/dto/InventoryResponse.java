package com.stockpilot.inventory.dto;

import com.stockpilot.inventory.entity.Inventory;

import java.math.BigDecimal;
import java.util.UUID;

public record InventoryResponse(

        UUID branchId,
        UUID productId,
        BigDecimal quantityOnHand,
        BigDecimal reservedQuantity,
        BigDecimal availableQuantity,
        BigDecimal sellableQuantity,
        BigDecimal inventoryValue,
        BigDecimal averageCost

) {

    public static InventoryResponse from(Inventory inventory) {

        return new InventoryResponse(
                inventory.getBranchId(),
                inventory.getProductId(),
                inventory.getQuantityOnHand(),
                inventory.getReservedQuantity(),
                inventory.getAvailableQuantity(),
                inventory.getSellableQuantity(),
                inventory.getInventoryValue(),
                inventory.getAverageCost()
        );
    }

    public static InventoryResponse empty(
            UUID branchId, UUID productId) {

        return new InventoryResponse(
                branchId, productId,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );
    }
}