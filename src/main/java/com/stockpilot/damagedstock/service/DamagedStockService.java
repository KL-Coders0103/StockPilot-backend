package com.stockpilot.damagedstock.service;

import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;

import com.stockpilot.damagedstock.dto.*;
import com.stockpilot.damagedstock.entity.DamagedStock;
import com.stockpilot.damagedstock.repository.DamagedStockRepository;

import com.stockpilot.inventory.dto.StockMovementResponse;
import com.stockpilot.inventory.service.InventoryAccess;
import com.stockpilot.inventory.service.InventoryService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DamagedStockService {

    private final DamagedStockRepository repository;

    private final InventoryAccess access;

    private final InventoryService inventoryService;

    // RECORD DAMAGED STOCK

    @Transactional
    public DamagedStockResponse record(
            RecordDamageRequest request) {

        TenantContext context = access.require(
                request.branchId(), true, false);

        StockMovementResponse movement =
                inventoryService.recordDamage(

                        request.requestId(),

                        request.branchId(),

                        request.batchId(),

                        request.quantity(),

                        request.reason()
                );

        BigDecimal lossAmount =
                request.quantity()
                        .multiply(movement.unitCost());

        DamagedStock damage = DamagedStock.builder()

                .id(UUID.randomUUID())

                .businessId(context.getBusinessId())

                .branchId(request.branchId())

                .productId(movement.productId())

                .batchId(request.batchId())

                .requestId(request.requestId())

                .movementId(movement.id())

                .quantity(request.quantity())

                .unitCost(movement.unitCost())

                .lossAmount(lossAmount)

                .reason(request.reason())

                .recordedBy(context.getUserId())

                .createdAt(movement.createdAt())

                .build();

        return DamagedStockResponse.from(
                repository.save(damage)
        );
    }

    // LIST DAMAGED STOCK

    @Transactional(readOnly = true)
    public List<DamagedStockResponse> list(
            UUID branchId) {

        UUID businessId = access.require(
                branchId, false, false)
                .getBusinessId();

        return repository
                .findByBusinessIdAndBranchIdOrderByCreatedAtDesc(

                        businessId,

                        branchId
                )
                .stream()

                .map(DamagedStockResponse::from)

                .toList();
    }

    // GET DAMAGED STOCK DETAILS

    @Transactional(readOnly = true)
    public DamagedStockResponse get(

            UUID id,

            UUID branchId) {

        UUID businessId = access.require(
                branchId, false, false)
                .getBusinessId();

        DamagedStock damage = repository

                .findByIdAndBusinessIdAndBranchId(

                        id,

                        businessId,

                        branchId
                )

                .orElseThrow(() ->

                        AppException.notFound(
                                "Damaged stock record not found")
                );

        return DamagedStockResponse.from(damage);
    }

    // TOTAL DAMAGED STOCK LOSS

    @Transactional(readOnly = true)
    public BigDecimal totalLoss(UUID branchId) {

        return list(branchId)
                .stream()

                .map(DamagedStockResponse::lossAmount)

                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }
}