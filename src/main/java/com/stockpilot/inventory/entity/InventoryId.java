package com.stockpilot.inventory.entity;

import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class InventoryId implements Serializable {

    private UUID businessId;
    private UUID branchId;
    private UUID productId;
}