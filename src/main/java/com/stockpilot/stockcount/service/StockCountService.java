package com.stockpilot.stockcount.service;

import com.stockpilot.batch.entity.Batch;
import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.batch.repository.BatchRepository;

import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;

import com.stockpilot.inventory.dto.AdjustmentRequest;
import com.stockpilot.inventory.service.InventoryAccess;
import com.stockpilot.inventory.service.InventoryService;

import com.stockpilot.stockcount.dto.*;
import com.stockpilot.stockcount.entity.*;
import com.stockpilot.stockcount.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StockCountService {

    private final StockCountRepository countRepository;

    private final StockCountItemRepository itemRepository;

    private final BatchRepository batchRepository;

    private final InventoryAccess access;

    private final InventoryService inventoryService;

    // FIND STOCK COUNT

    private StockCount findCount(

            UUID id,
            UUID businessId,
            UUID branchId) {

        return countRepository
                .findByIdAndBusinessIdAndBranchId(
                        id, businessId, branchId)
                .orElseThrow(() ->
                        AppException.notFound(
                                "Stock count not found"));
    }

    // FIND BATCH

    private Batch findBatch(

            UUID batchId,
            UUID businessId,
            UUID branchId) {

        return batchRepository
                .findByIdAndBusinessIdAndBranchId(
                        batchId, businessId, branchId)
                .orElseThrow(() ->
                        AppException.notFound(
                                "Batch not found"));
    }

    // GET COUNT ITEMS

    private List<StockCountItem> getItems(
            StockCount count) {

        return itemRepository
                .findByCountIdAndBusinessIdAndBranchId(

                        count.getId(),

                        count.getBusinessId(),

                        count.getBranchId()
                );
    }

    // VALIDATE STOCK SNAPSHOT

    private Batch validateSnapshot(
            StockCountItem item) {

        Batch batch = findBatch(

                item.getBatchId(),

                item.getBusinessId(),

                item.getBranchId()
        );

        if (batch.getQuantity()
                .compareTo(item.getSystemQuantity()) != 0

                || !Objects.equals(
                        batch.getUpdatedAt(),
                        item.getSnapshotUpdatedAt())) {

            throw AppException.conflict(
                    "Batch changed after stock count creation. "
                    + "Cancel this count and create a new one."
            );
        }

        return batch;
    }

    // CREATE STOCK COUNT

    @Transactional
    @Auditable(entityType = "STOCK_COUNT", action = "CREATE")
    public StockCountResponse create(
            CreateCountRequest request) {

        TenantContext context = access.require(
                request.branchId(), true, false);

        Set<UUID> batchIds =
                new LinkedHashSet<>(request.batchIds());

        if (batchIds.size() != request.batchIds().size()) {

            throw AppException.badRequest(
                    "Duplicate batch IDs are not allowed");
        }
        UUID countId = UUID.randomUUID();
        StockCount count = StockCount.builder()

        		.id(countId)
        		.countNumber("SC-" + countId)

                .businessId(context.getBusinessId())

                .branchId(request.branchId())

                .notes(request.notes())

                .status("DRAFT")

                .createdBy(context.getUserId())

                .createdAt(Instant.now())

                .build();

        countRepository.saveAndFlush(count);

        List<StockCountItem> items = new ArrayList<>();

        for (UUID batchId : batchIds) {

            Batch batch = findBatch(

                    batchId,

                    count.getBusinessId(),

                    count.getBranchId()
            );

            StockCountItem item =
                    StockCountItem.builder()

                    .id(UUID.randomUUID())

                    .countId(count.getId())

                    .businessId(count.getBusinessId())

                    .branchId(count.getBranchId())

                    .batchId(batch.getId())

                    .productId(batch.getProductId())

                    .systemQuantity(batch.getQuantity())

                    .snapshotUpdatedAt(batch.getUpdatedAt())

                    .build();

            items.add(item);
        }

        itemRepository.saveAll(items);

        return toResponse(count, items);
    }

    // LIST STOCK COUNTS

    @Transactional(readOnly = true)
    public List<StockCountResponse> list(
            UUID branchId) {

        UUID businessId = access.require(
                branchId, false, false)
                .getBusinessId();

        return countRepository
                .findByBusinessIdAndBranchIdOrderByCreatedAtDesc(
                        businessId,
                        branchId)
                .stream()
                .map(count ->
                        toResponse(count, getItems(count)))
                .toList();
    }

    // GET STOCK COUNT DETAILS

    @Transactional(readOnly = true)
    public StockCountResponse get(
            UUID id, UUID branchId) {

        UUID businessId = access.require(
                branchId, false, false)
                .getBusinessId();

        StockCount count = findCount(
                id, businessId, branchId);

        return toResponse(count, getItems(count));
    }

    // SUBMIT PHYSICAL STOCK COUNT

    @Transactional
    @Auditable(entityType = "STOCK_COUNT", action = "SUBMIT")
    public StockCountResponse submit(

            UUID id,

            UUID branchId,

            SubmitCountRequest request) {

        UUID businessId = access.require(
                branchId, true, false)
                .getBusinessId();

        StockCount count = findCount(
                id, businessId, branchId);

        if (!"DRAFT".equals(count.getStatus())) {

            throw AppException.conflict(
                    "Only draft stock counts can be submitted");
        }

        List<StockCountItem> items = getItems(count);

        Map<UUID, SubmitCountRequest.CountItemRequest>
                submittedItems = new HashMap<>();

        for (var requestItem : request.items()) {

            if (submittedItems.put(
                    requestItem.itemId(),
                    requestItem) != null) {

                throw AppException.badRequest(
                        "Duplicate stock count item");
            }
        }

        if (submittedItems.size() != items.size()) {

            throw AppException.badRequest(
                    "Submit quantities for every count item");
        }

        for (StockCountItem item : items) {

            var submitted = submittedItems.get(item.getId());

            if (submitted == null) {

                throw AppException.badRequest(
                        "Invalid or missing stock count item");
            }

            Batch batch = validateSnapshot(item);

            BigDecimal counted =
                    submitted.countedQuantity();

            if (counted.compareTo(
                    batch.getReservedQuantity()) < 0) {

                throw AppException.conflict(
                        "Counted quantity is below reserved stock");
            }

            BigDecimal difference = counted.subtract(
                    item.getSystemQuantity());

            if (difference.signum() > 0
                    && submitted.adjustmentCost() == null) {

                throw AppException.badRequest(
                        "Unit cost is required for excess stock");
            }

            item.setCountedQuantity(counted);

            item.setAdjustmentCost(
                    submitted.adjustmentCost()
            );
        }

        itemRepository.saveAll(items);

        count.setStatus("SUBMITTED");

        count.setSubmittedAt(Instant.now());

        countRepository.save(count);

        return toResponse(count, items);
    }

    // GET DISCREPANCIES

    @Transactional(readOnly = true)
    public List<DiscrepancyResponse> discrepancies(

            UUID id,

            UUID branchId) {

        UUID businessId = access.require(
                branchId, false, false)
                .getBusinessId();

        StockCount count = findCount(
                id, businessId, branchId);

        return getItems(count)
                .stream()
                .map(DiscrepancyResponse::from)

                .filter(item ->
                        item.discrepancy() != null
                        && item.discrepancy().signum() != 0)

                .toList();
    }

    // RECONCILE STOCK

    @Transactional
    @Auditable(entityType = "STOCK_COUNT", action = "RECONCILE")
    public StockCountResponse reconcile(

            UUID id,

            UUID branchId) {

        TenantContext context = access.require(
                branchId, true, true);

        StockCount count = findCount(

                id,

                context.getBusinessId(),

                branchId
        );

        if (!"SUBMITTED".equals(count.getStatus())) {

            throw AppException.conflict(
                    "Only submitted stock counts can be reconciled");
        }

        List<StockCountItem> items = getItems(count);

        // Validate all batches before making any adjustments.

        for (StockCountItem item : items) {

            validateSnapshot(item);

            if (item.getCountedQuantity() == null) {

                throw AppException.conflict(
                        "Stock count is incomplete");
            }
        }

        for (StockCountItem item : items) {

            BigDecimal difference =
                    item.getCountedQuantity()
                            .subtract(item.getSystemQuantity());

            if (difference.signum() == 0) {

                continue;
            }

            AdjustmentRequest adjustment =
                    new AdjustmentRequest(

                            UUID.randomUUID(),

                            branchId,

                            item.getBatchId(),

                            item.getCountedQuantity(),

                            item.getAdjustmentCost(),

                            "Stock count reconciliation: "
                                    + count.getId()
                    );

            inventoryService.adjust(adjustment);
        }

        count.setStatus("RECONCILED");

        count.setReconciledBy(context.getUserId());

        count.setReconciledAt(Instant.now());

        countRepository.save(count);

        return toResponse(count, items);
    }

    // CANCEL STOCK COUNT

    @Transactional
    @Auditable(entityType = "STOCK_COUNT", action = "CANCEL")
    public StockCountResponse cancel(

            UUID id,

            UUID branchId) {

        UUID businessId = access.require(
                branchId, true, true)
                .getBusinessId();

        StockCount count = findCount(
                id, businessId, branchId);

        if (!"DRAFT".equals(count.getStatus())
                && !"SUBMITTED".equals(count.getStatus())) {

            throw AppException.conflict(
                    "Stock count cannot be cancelled");
        }

        count.setStatus("CANCELLED");

        countRepository.save(count);

        return toResponse(count, getItems(count));
    }

    // RESPONSE MAPPING

    private StockCountResponse toResponse(

            StockCount count,

            List<StockCountItem> items) {

    	return new StockCountResponse(

    	        count.getId(),
    	        count.getCountNumber(),
    	        count.getBranchId(),
    	        count.getStatus(),
    	        count.getNotes(),
    	        count.getCreatedBy(),
    	        count.getReconciledBy(),
    	        count.getCreatedAt(),
    	        count.getSubmittedAt(),
    	        count.getReconciledAt(),

    	        items.stream()
    	                .map(DiscrepancyResponse::from)
    	                .toList()
    	);
    }
}