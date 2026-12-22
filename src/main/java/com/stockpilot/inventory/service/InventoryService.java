package com.stockpilot.inventory.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.batch.entity.Batch;
import com.stockpilot.batch.repository.BatchRepository;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;
import com.stockpilot.inventory.dto.*;
import com.stockpilot.inventory.entity.StockMovement;
import com.stockpilot.inventory.repository.InventoryRepository;
import com.stockpilot.inventory.repository.StockMovementRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;

import java.util.Objects;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final BatchRepository batchRepository;
    private final StockMovementRepository movementRepository;
    private final InventoryAccess access;

    private Batch findBatch(
            UUID batchId,
            UUID branchId,
            UUID businessId) {

        return batchRepository
                .findByIdAndBusinessIdAndBranchId(
                        batchId, businessId, branchId)
                .orElseThrow(() ->
                        AppException.notFound("Batch not found"));
        
        //new add to inventory service class
        
        
    }

    private BigDecimal sellable(
            Batch batch, LocalDate today) {

        if (!"ACTIVE".equals(batch.getStatus())) {
            return BigDecimal.ZERO;
        }

        if (batch.getExpiryDate() != null
                && batch.getExpiryDate().isBefore(today)) {

            return BigDecimal.ZERO;
        }

        return batch.getQuantity()
                .subtract(batch.getReservedQuantity());
    }

    private void validateQuantity(BigDecimal quantity) {

        if (quantity == null
                || quantity.signum() <= 0
                || quantity.scale() > 3
                || quantity.precision() - quantity.scale() > 16) {

            throw AppException.badRequest(
                    "Invalid stock quantity");
        }
    }

    private void updateAverageCost(
            Batch batch,
            BigDecimal quantity,
            BigDecimal unitCost) {

        if (unitCost == null
                || unitCost.signum() < 0
                || unitCost.scale() > 6
                || unitCost.precision() - unitCost.scale() > 13) {

            throw AppException.badRequest(
                    "Valid unit cost is required");
        }

        BigDecimal oldValue = batch.getQuantity()
                .multiply(batch.getUnitCost());

        BigDecimal newValue = quantity.multiply(unitCost);

        BigDecimal totalQuantity =
                batch.getQuantity().add(quantity);

        BigDecimal averageCost = oldValue
                .add(newValue)
                .divide(
                        totalQuantity,
                        6,
                        RoundingMode.HALF_UP
                );

        batch.setUnitCost(averageCost);
    }

    private StockMovementResponse recordMovement(
            TenantContext ctx,
            Batch batch,
            String type,
            BigDecimal change,
            BigDecimal movementCost,
            String reason) {

        BigDecimal newQuantity =
                batch.getQuantity().add(change);

        if (newQuantity.signum() < 0
                || newQuantity.compareTo(
                        batch.getReservedQuantity()) < 0) {

            throw AppException.conflict(
                    "Insufficient available stock");
        }

        batch.setQuantity(newQuantity);
        batch.setUpdatedAt(Instant.now());

        batchRepository.save(batch);

        StockMovement movement = StockMovement.builder()
                .id(UUID.randomUUID())
                .businessId(ctx.getBusinessId())
                .branchId(batch.getBranchId())
                .productId(batch.getProductId())
                .batchId(batch.getId())
                .movementType(type)
                .quantityChange(change)
                .quantityAfter(newQuantity)
                .unitCost(movementCost)
                .reason(reason)
                .createdBy(ctx.getUserId())
                .createdAt(Instant.now())
                .build();

        return StockMovementResponse.from(
                movementRepository.save(movement)
        );
    }

    // STOCK IN

    @Transactional
    @Auditable(entityType = "INVENTORY", action = "STOCK_IN")
    public StockMovementResponse stockIn(
            StockInRequest request) {

        validateQuantity(request.quantity());

        TenantContext ctx =
                access.require(request.branchId(), true, false);

        access.claimRequest(
                ctx.getBusinessId(),
                request.branchId(),
                request.requestId()
        );

        Batch batch = findBatch(
                request.batchId(),
                request.branchId(),
                ctx.getBusinessId()
        );

        updateAverageCost(
                batch,
                request.quantity(),
                request.unitCost()
        );

        return recordMovement(
                ctx,
                batch,
                "STOCK_IN",
                request.quantity(),
                request.unitCost(),
                request.reason()
        );
    }

    // STOCK OUT USING FEFO

    @Transactional
    @Auditable(entityType = "INVENTORY", action = "STOCK_OUT")
    public List<StockMovementResponse> stockOut(
            StockOutRequest request) {

        validateQuantity(request.quantity());

        TenantContext ctx =
                access.require(request.branchId(), true, false);

        access.validateProduct(
                ctx.getBusinessId(),
                request.productId()
        );

        access.claimRequest(
                ctx.getBusinessId(),
                request.branchId(),
                request.requestId()
        );

        LocalDate today = LocalDate.now(ZoneOffset.UTC);

        List<Batch> batches =
                batchRepository.findFefoBatches(
                        ctx.getBusinessId(),
                        request.branchId(),
                        request.productId()
                );

        BigDecimal totalStock = batches.stream()
                .map(b -> sellable(b, today))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalStock.compareTo(request.quantity()) < 0) {

            throw AppException.conflict(
                    "Insufficient sellable stock");
        }

        BigDecimal remaining = request.quantity();

        List<StockMovementResponse> result =
                new ArrayList<>();

        for (Batch batch : batches) {

            if (remaining.signum() == 0) {
                break;
            }

            BigDecimal deduction =
                    sellable(batch, today).min(remaining);

            if (deduction.signum() == 0) {
                continue;
            }

            result.add(recordMovement(
                    ctx,
                    batch,
                    "STOCK_OUT",
                    deduction.negate(),
                    batch.getUnitCost(),
                    request.reason()
            ));

            remaining = remaining.subtract(deduction);
        }

        return result;
    }

    // MANUAL STOCK ADJUSTMENT

    @Transactional
    @Auditable(entityType = "INVENTORY", action = "ADJUSTMENT")
    public StockMovementResponse adjust(
            AdjustmentRequest request) {

        TenantContext ctx =
                access.require(request.branchId(), true, true);

        access.claimRequest(
                ctx.getBusinessId(),
                request.branchId(),
                request.requestId()
        );

        Batch batch = findBatch(
                request.batchId(),
                request.branchId(),
                ctx.getBusinessId()
        );

        if (request.countedQuantity() == null
                || request.countedQuantity().signum() < 0
                || request.countedQuantity().scale() > 3
                || request.countedQuantity().precision()
                   - request.countedQuantity().scale() > 16) {

            throw AppException.badRequest(
                    "Invalid counted quantity");
        }

        BigDecimal difference =
                request.countedQuantity()
                       .subtract(batch.getQuantity());

        if (difference.signum() == 0) {
            throw AppException.badRequest(
                    "No stock difference found");
        }

        if (request.countedQuantity().compareTo(
                batch.getReservedQuantity()) < 0) {

            throw AppException.conflict(
                    "Counted stock is below reserved stock");
        }

        BigDecimal movementCost = batch.getUnitCost();

        if (difference.signum() > 0) {

            updateAverageCost(
                    batch,
                    difference,
                    request.unitCost()
            );

            movementCost = request.unitCost();
        }

        return recordMovement(
                ctx,
                batch,
                "ADJUSTMENT",
                difference,
                movementCost,
                request.reason()
        );
    }

    // INVENTORY LIST

    @Transactional(readOnly = true)
    public List<InventoryResponse> list(UUID branchId) {

        UUID businessId =
                access.require(branchId, false, false)
                      .getBusinessId();

        return inventoryRepository
                .findByBusinessIdAndBranchId(
                        businessId, branchId)
                .stream()
                .map(InventoryResponse::from)
                .toList();
    }

    // PRODUCT WISE INVENTORY

    @Transactional(readOnly = true)
    public InventoryResponse getProductInventory(
            UUID productId, UUID branchId) {

        UUID businessId =
                access.require(branchId, false, false)
                      .getBusinessId();

        access.validateProduct(businessId, productId);

        return inventoryRepository
                .findByBusinessIdAndBranchIdAndProductId(
                        businessId, branchId, productId)
                .map(InventoryResponse::from)
                .orElseGet(() ->
                        InventoryResponse.empty(
                                branchId, productId));
    }

    // LOW STOCK

    @Transactional(readOnly = true)
    public List<InventoryResponse> lowStock(
            UUID branchId, BigDecimal threshold) {

        if (threshold == null || threshold.signum() < 0) {
            throw AppException.badRequest(
                    "Invalid stock threshold");
        }

        return list(branchId).stream()
                .filter(inventory ->
                        inventory.sellableQuantity()
                                 .compareTo(threshold) <= 0)
                .toList();
    }

    // STOCK MOVEMENT HISTORY

    @Transactional(readOnly = true)
    public Page<StockMovementResponse> movements(
            UUID branchId,
            UUID productId,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw AppException.badRequest(
                    "Invalid pagination");
        }

        UUID businessId =
                access.require(branchId, false, false)
                      .getBusinessId();

        Pageable pageable = PageRequest.of(page, size);

        Page<StockMovement> movements;

        if (productId == null) {

            movements = movementRepository
                    .findByBusinessIdAndBranchIdOrderByCreatedAtDescIdDesc(
                            businessId, branchId, pageable);

        } else {

            movements = movementRepository
                    .findByBusinessIdAndBranchIdAndProductIdOrderByCreatedAtDescIdDesc(
                            businessId,
                            branchId,
                            productId,
                            pageable
                    );
        }

        return movements.map(StockMovementResponse::from);
    }

    // INVENTORY SUMMARY

    @Transactional(readOnly = true)
    public InventorySummaryResponse summary(UUID branchId) {

        List<InventoryResponse> inventory = list(branchId);

        long unavailableProducts = inventory.stream()
                .filter(i -> i.sellableQuantity().signum() == 0)
                .count();

        BigDecimal value = inventory.stream()
                .map(InventoryResponse::inventoryValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new InventorySummaryResponse(
                branchId,
                inventory.size(),
                unavailableProducts,
                value
        );
    }

    // INVENTORY VALUATION

    @Transactional(readOnly = true)
    public BigDecimal valuation(UUID branchId) {

        return list(branchId).stream()
                .map(InventoryResponse::inventoryValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    
    // new added method 
    
    
    @Transactional
    public StockMovementResponse recordDamage(

            UUID requestId,

            UUID branchId,

            UUID batchId,

            BigDecimal quantity,

            String reason) {

        validateQuantity(quantity);

        TenantContext context =
                access.require(branchId, true, false);

        access.claimRequest(

                context.getBusinessId(),

                branchId,

                requestId
        );

        Batch batch = findBatch(

                batchId,

                branchId,

                context.getBusinessId()
        );

        BigDecimal available = batch.getQuantity()
                .subtract(batch.getReservedQuantity());

        if (available.compareTo(quantity) < 0) {

            throw AppException.conflict(
                    "Insufficient unreserved stock");
        }

        return recordMovement(

                context,

                batch,

                "ADJUSTMENT",

                quantity.negate(),

                batch.getUnitCost(),

                reason
        );
    }
    
    public record TransferMovements(

            UUID productId,

            UUID destinationBatchId,

            BigDecimal unitCost,

            UUID outgoingMovementId,

            UUID incomingMovementId

    ) {}

    @Transactional
    public TransferMovements transferBatch(

            UUID sourceBranchId,

            UUID destinationBranchId,

            UUID sourceBatchId,

            BigDecimal quantity,

            UUID transferId) {

        validateQuantity(quantity);

        if (sourceBranchId.equals(destinationBranchId)) {

            throw AppException.badRequest(
                    "Source and destination branches must differ");
        }

        // Acquire both branch locks in a consistent order.

        UUID first = sourceBranchId.compareTo(
                destinationBranchId) < 0
                ? sourceBranchId : destinationBranchId;

        UUID second = first.equals(sourceBranchId)
                ? destinationBranchId : sourceBranchId;

        TenantContext context =
                access.require(first, true, true);

        access.require(second, true, true);

        Batch source = findBatch(

                sourceBatchId,

                sourceBranchId,

                context.getBusinessId()
        );

        if (sellable(source, LocalDate.now(ZoneOffset.UTC))
                .compareTo(quantity) < 0) {

            throw AppException.conflict(
                    "Insufficient transferable stock");
        }

        Batch destination = batchRepository

                .findByBusinessIdAndBranchIdAndProductIdAndBatchNumber(

                        context.getBusinessId(),

                        destinationBranchId,

                        source.getProductId(),

                        source.getBatchNumber()
                )

                .orElseGet(() -> {

                    Instant now = Instant.now();

                    return batchRepository.saveAndFlush(

                            Batch.builder()

                            .id(UUID.randomUUID())

                            .businessId(context.getBusinessId())

                            .branchId(destinationBranchId)

                            .productId(source.getProductId())

                            .batchNumber(source.getBatchNumber())

                            .manufacturingDate(
                                    source.getManufacturingDate())

                            .expiryDate(source.getExpiryDate())

                            .quantity(BigDecimal.ZERO)

                            .reservedQuantity(BigDecimal.ZERO)

                            .unitCost(BigDecimal.ZERO)

                            .status("ACTIVE")

                            .createdAt(now)

                            .updatedAt(now)

                            .build()
                    );
                });

        if (!"ACTIVE".equals(destination.getStatus())

                || !Objects.equals(
                        destination.getManufacturingDate(),
                        source.getManufacturingDate())

                || !Objects.equals(
                        destination.getExpiryDate(),
                        source.getExpiryDate())) {

            throw AppException.conflict(
                    "Destination batch metadata or status conflicts");
        }

        BigDecimal cost = source.getUnitCost();

        StockMovementResponse outgoing = recordMovement(

                context,

                source,

                "STOCK_OUT",

                quantity.negate(),

                cost,

                "Stock transfer OUT: " + transferId
        );

        updateAverageCost(destination, quantity, cost);

        StockMovementResponse incoming = recordMovement(

                context,

                destination,

                "STOCK_IN",

                quantity,

                cost,

                "Stock transfer IN: " + transferId
        );

        return new TransferMovements(

                source.getProductId(),

                destination.getId(),

                cost,

                outgoing.id(),

                incoming.id()
        );
    }
    
}