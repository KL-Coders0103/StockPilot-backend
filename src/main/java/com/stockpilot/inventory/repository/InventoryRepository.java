package com.stockpilot.inventory.repository;

import com.stockpilot.inventory.entity.Inventory;
import com.stockpilot.inventory.entity.InventoryId;

import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository
        extends Repository<Inventory, InventoryId> {

    List<Inventory> findByBusinessIdAndBranchId(
            UUID businessId, UUID branchId);

    Optional<Inventory>
        findByBusinessIdAndBranchIdAndProductId(
                UUID businessId,
                UUID branchId,
                UUID productId
        );
}