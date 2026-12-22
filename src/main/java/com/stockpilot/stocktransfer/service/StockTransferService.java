package com.stockpilot.stocktransfer.service;

import com.stockpilot.common.exception.AppException;
import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.common.security.TenantContext;

import com.stockpilot.inventory.service.InventoryAccess;
import com.stockpilot.inventory.service.InventoryService;

import com.stockpilot.stocktransfer.dto.*;
import com.stockpilot.stocktransfer.entity.*;
import com.stockpilot.stocktransfer.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StockTransferService {

    private final StockTransferRepository transferRepository;

    private final StockTransferItemRepository itemRepository;

    private final InventoryService inventoryService;

    private final InventoryAccess access;

    @Transactional
    @Auditable(
    	    entityType = "STOCK_TRANSFER",
    	    action = "CREATE"
    	)
    public TransferResponse create(
            CreateTransferRequest request) {

        UUID source = request.sourceBranchId();

        UUID destination = request.destinationBranchId();

        if (source.equals(destination)) {

            throw AppException.badRequest(
                    "Cannot transfer stock to the same branch");
        }

        UUID first = source.compareTo(destination) < 0
                ? source : destination;

        UUID second = first.equals(source)
                ? destination : source;

        TenantContext context =
                access.require(first, true, true);

        access.require(second, true, true);

        if (transferRepository.existsByBusinessIdAndRequestId(

                context.getBusinessId(),

                request.requestId())) {

            throw AppException.conflict(
                    "Transfer has already been processed");
        }

        Set<UUID> batchIds = new HashSet<>();

        for (var item : request.items()) {

            if (!batchIds.add(item.batchId())) {

                throw AppException.badRequest(
                        "Duplicate source batch");
            }
        }
        UUID transferId = UUID.randomUUID();
        StockTransfer transfer = StockTransfer.builder()

        		.id(transferId)
        		.transferNumber("ST-" + transferId)

                .businessId(context.getBusinessId())

                .requestId(request.requestId())

                .sourceBranchId(source)

                .destinationBranchId(destination)

                .status("COMPLETED")

                .notes(request.notes())

                .createdBy(context.getUserId())

                .createdAt(Instant.now())

                .build();

        transferRepository.saveAndFlush(transfer);

        List<StockTransferItem> items = new ArrayList<>();

        for (var requestItem : request.items()) {

            var result = inventoryService.transferBatch(

                    source,

                    destination,

                    requestItem.batchId(),

                    requestItem.quantity(),

                    transfer.getId()
            );

            StockTransferItem item =
                    StockTransferItem.builder()

                    .id(UUID.randomUUID())

                    .transferId(transfer.getId())

                    .businessId(context.getBusinessId())

                    .sourceBranchId(source)

                    .destinationBranchId(destination)

                    .productId(result.productId())

                    .sourceBatchId(requestItem.batchId())

                    .destinationBatchId(
                            result.destinationBatchId())

                    .quantity(requestItem.quantity())

                    .unitCost(result.unitCost())

                    .outgoingMovementId(
                            result.outgoingMovementId())

                    .incomingMovementId(
                            result.incomingMovementId())

                    .build();

            items.add(item);
        }

        itemRepository.saveAll(items);

        return toResponse(transfer, items);
    }

    @Transactional(readOnly = true)
    public List<TransferResponse> list(UUID branchId) {

        UUID businessId = access.require(
                branchId, false, true)
                .getBusinessId();

        return transferRepository

                .findByBranch(businessId, branchId)

                .stream()

                .map(transfer -> toResponse(

                        transfer,

                        itemRepository
                            .findByTransferIdAndBusinessId(

                                    transfer.getId(),

                                    businessId
                            )
                ))

                .toList();
    }

    @Transactional(readOnly = true)
    public TransferResponse get(

            UUID id,

            UUID branchId) {

        UUID businessId = access.require(
                branchId, false, true)
                .getBusinessId();

        StockTransfer transfer = transferRepository

                .findByIdAndBusinessId(id, businessId)

                .filter(t ->
                        branchId.equals(t.getSourceBranchId())
                        || branchId.equals(
                                t.getDestinationBranchId()))

                .orElseThrow(() ->
                        AppException.notFound(
                                "Stock transfer not found"));

        return toResponse(

                transfer,

                itemRepository.findByTransferIdAndBusinessId(

                        id,

                        businessId
                )
        );
    }

    private TransferResponse toResponse(

            StockTransfer transfer,

            List<StockTransferItem> items) {

    	return new TransferResponse(

    	        transfer.getId(),

    	        transfer.getTransferNumber(),

    	        transfer.getSourceBranchId(),
    	        transfer.getDestinationBranchId(),
    	        transfer.getStatus(),
    	        transfer.getNotes(),
    	        transfer.getCreatedBy(),
    	        transfer.getCreatedAt(),

    	        items.stream()
    	            .map(item ->
    	                new TransferResponse.TransferItemResponse(

    	                    item.getProductId(),
    	                    item.getSourceBatchId(),
    	                    item.getDestinationBatchId(),
    	                    item.getQuantity(),
    	                    item.getUnitCost(),
    	                    item.getOutgoingMovementId(),
    	                    item.getIncomingMovementId()

    	                ))
    	            .toList()
    	);
    }
}