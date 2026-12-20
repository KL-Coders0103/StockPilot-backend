package com.stockpilot.salesreturns.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;
import com.stockpilot.inventory.dto.StockInRequest;
import com.stockpilot.inventory.service.InventoryService;
import com.stockpilot.sales.entity.SaleItem;
import com.stockpilot.sales.repository.SaleItemRepository;
import com.stockpilot.sales.repository.SaleRepository;
import com.stockpilot.salesreturns.dto.*;
import com.stockpilot.salesreturns.entity.SalesReturn;
import com.stockpilot.salesreturns.entity.SalesReturnItem;
import com.stockpilot.salesreturns.repository.SalesReturnItemRepository;
import com.stockpilot.salesreturns.repository.SalesReturnRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SalesReturnService {

    private final SalesReturnRepository returnRepo;
    private final SalesReturnItemRepository itemRepo;
    private final SaleRepository saleRepo;
    private final SaleItemRepository saleItemRepo;
    private final InventoryService inventoryService;

    private TenantContext ctx() {
        return (TenantContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
    }

    public Page<SalesReturnResponse> list(Pageable pageable) {
        return returnRepo.findByBusinessId(ctx().getBusinessId(), pageable)
            .map(this::toResponse);
    }

    public SalesReturnResponse get(UUID id) {
        SalesReturn sr = returnRepo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Sales return not found"));
        return toResponse(sr);
    }

    @Transactional
    @Auditable(entityType = "SALES_RETURN", action = "CREATE")
    public SalesReturnResponse create(CreateSalesReturnRequest req) {
        UUID businessId = ctx().getBusinessId();

        // Verify sale exists for this business
        saleRepo.findByIdAndBusinessId(req.saleId(), businessId)
            .orElseThrow(() -> AppException.notFound("Sale not found"));

        String returnNumber = generateNumber("SR", businessId);

        SalesReturn sr = SalesReturn.builder()
            .id(UUID.randomUUID())
            .businessId(businessId)
            .branchId(req.branchId())
            .saleId(req.saleId())
            .returnNumber(returnNumber)
            .returnDate(LocalDate.now())
            .status("DRAFT")
            .reason(req.reason())
            .createdBy(ctx().getUserId())
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
        returnRepo.save(sr);

        for (SalesReturnItemRequest item : req.items()) {
            SaleItem saleItem = saleItemRepo.findById(item.saleItemId())
                .orElseThrow(() -> AppException.notFound("Sale item not found"));

            if (item.quantity().compareTo(saleItem.getQuantity()) > 0) {
                throw AppException.badRequest("Return quantity exceeds sold quantity");
            }

            if ("RESTOCK".equals(item.disposition()) && item.batchId() == null) {
                throw AppException.badRequest("Batch ID is required for RESTOCK disposition");
            }

            SalesReturnItem sri = SalesReturnItem.builder()
                .id(UUID.randomUUID())
                .salesReturnId(sr.getId())
                .saleItemId(saleItem.getId())
                .productId(saleItem.getProductId())
                .batchId(item.batchId())
                .quantity(item.quantity())
                .unitPrice(saleItem.getUnitPrice())
                .disposition(item.disposition())
                .build();
            itemRepo.save(sri);
        }

        return toResponse(sr);
    }

    @Transactional
    @Auditable(entityType = "SALES_RETURN", action = "SUBMIT")
    public SalesReturnResponse submit(UUID id) {
        SalesReturn sr = returnRepo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Sales return not found"));

        if (!"DRAFT".equals(sr.getStatus())) {
            throw AppException.badRequest("Only draft returns can be submitted");
        }

        List<SalesReturnItem> items = itemRepo.findBySalesReturnId(sr.getId());
        for (SalesReturnItem item : items) {
            if ("RESTOCK".equals(item.getDisposition())) {
                StockInRequest stockIn = new StockInRequest(
                    UUID.randomUUID(),
                    sr.getBranchId(),
                    item.getBatchId(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    "Sales return: " + sr.getReturnNumber()
                );
                inventoryService.stockIn(stockIn);
            }
            
            // DAMAGED / QUARANTINE — koi stock-in nahi
            // (Damaged stock module — Dev 1 banayega)
        }

        sr.setStatus("SUBMITTED");
        sr.setUpdatedAt(Instant.now());
        returnRepo.save(sr);
        return toResponse(sr);
    }

    private String generateNumber(String prefix, UUID businessId) {
        return prefix + "-" + System.currentTimeMillis() % 100000;
    }

    private SalesReturnResponse toResponse(SalesReturn sr) {
        List<SalesReturnItem> items = itemRepo.findBySalesReturnId(sr.getId());
        return new SalesReturnResponse(
            sr.getId(), sr.getBranchId(), sr.getSaleId(),
            sr.getReturnNumber(), sr.getReturnDate(), sr.getStatus(),
            sr.getReason(),
            items.stream().map(i -> new SalesReturnItemResponse(
                i.getId(), i.getSaleItemId(), i.getProductId(),
                i.getBatchId(), i.getQuantity(), i.getUnitPrice(),
                i.getDisposition())).toList()
        );
    }
}