package com.stockpilot.stocktransfer.repository;

import com.stockpilot.stocktransfer.entity.StockTransferItem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StockTransferItemRepository
        extends JpaRepository<StockTransferItem, UUID> {

    List<StockTransferItem>
        findByTransferIdAndBusinessId(

                UUID transferId,

                UUID businessId
        );
}