package com.stockpilot.purchase.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.batch.entity.Batch;
import com.stockpilot.batch.repository.BatchRepository;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;
import com.stockpilot.inventory.dto.StockInRequest;
import com.stockpilot.inventory.service.InventoryService;
import com.stockpilot.purchase.dto.*;
import com.stockpilot.purchase.entity.*;
import com.stockpilot.purchase.repository.*;
import com.stockpilot.supplierportal.entity.SupplierNotification;
import com.stockpilot.supplierportal.entity.SupplierPortalUser;
import com.stockpilot.supplierportal.repository.SupplierNotificationRepository;
import com.stockpilot.supplierportal.repository.SupplierPortalUserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PurchaseService {

    private final PurchaseOrderRepository poRepo;
    private final PurchaseOrderItemRepository poiRepo;
    private final GoodsReceiptRepository grRepo;
    private final GoodsReceiptItemRepository griRepo;
    private final SupplierInvoiceRepository siRepo;
    private final PurchaseReturnRepository prRepo;
    private final PurchaseReturnItemRepository priRepo;
    private final InventoryService inventoryService;
    private final BatchRepository batchRepository;
    private final SupplierNotificationRepository supplierNotificationRepo;
    private final SupplierPortalUserRepository supplierPortalUserRepo;

    private TenantContext ctx() {
        return (TenantContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
    }
    
    private void notifySupplierPortalUsers(PurchaseOrder po) {
        List<SupplierPortalUser> portalUsers = supplierPortalUserRepo
            .findByBusinessIdAndSupplierId(ctx().getBusinessId(), po.getSupplierId());

        for (SupplierPortalUser user : portalUsers) {
            SupplierNotification notification = SupplierNotification.builder()
                .id(UUID.randomUUID())
                .businessId(ctx().getBusinessId())
                .supplierPortalUserId(user.getId())
                .purchaseOrderId(po.getId())
                .type("PURCHASE_ORDER_ASSIGNED")
                .title("New Purchase Order: " + po.getOrderNumber())
                .message("You have been assigned a new purchase order: " + po.getOrderNumber())
                .read(false)
                .createdAt(Instant.now())
                .build();
            supplierNotificationRepo.save(notification);
        }
    }


    // ===== Purchase Order =====

    public Page<PurchaseOrderResponse> list(Pageable pageable) {
        return poRepo.findByBusinessId(ctx().getBusinessId(), pageable)
            .map(this::toPoResponse);
    }

    public PurchaseOrderResponse get(UUID id) {
        PurchaseOrder po = poRepo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));
        return toPoResponse(po);
    }

    @Transactional
    @Auditable(entityType = "PURCHASE_ORDER", action = "CREATE")
    public PurchaseOrderResponse create(CreatePurchaseOrderRequest req) {
        UUID businessId = ctx().getBusinessId();
        String orderNumber = generateNumber("PO", businessId);

        PurchaseOrder po = PurchaseOrder.builder()
            .id(UUID.randomUUID())
            .businessId(businessId)
            .branchId(req.branchId())
            .supplierId(req.supplierId())
            .orderNumber(orderNumber)
            .status("DRAFT")
            .orderDate(LocalDate.now())
            .expectedDelivery(req.expectedDelivery())
            .notes(req.notes())
            .createdBy(ctx().getUserId())
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
        poRepo.save(po);

        for (PurchaseOrderItemRequest item : req.items()) {
            PurchaseOrderItem poi = PurchaseOrderItem.builder()
                .id(UUID.randomUUID())
                .purchaseOrderId(po.getId())
                .productId(item.productId())
                .orderedQuantity(item.orderedQuantity())
                .receivedQuantity(BigDecimal.ZERO)
                .unitPrice(item.unitPrice())
                .build();
            poiRepo.save(poi);
        }

        return toPoResponse(po);
    }

    @Transactional
    @Auditable(entityType = "PURCHASE_ORDER", action = "SUBMIT")
    public PurchaseOrderResponse submit(UUID id) {
        PurchaseOrder po = poRepo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));
        if (!"DRAFT".equals(po.getStatus())) {
            throw AppException.badRequest("Only draft orders can be submitted");
        }
        po.setStatus("SUBMITTED");
        po.setUpdatedAt(Instant.now());
        poRepo.save(po);
        notifySupplierPortalUsers(po);
        return toPoResponse(po);
    }

    @Transactional
    @Auditable(entityType = "PURCHASE_ORDER", action = "CANCEL")
    public PurchaseOrderResponse cancel(UUID id) {
        PurchaseOrder po = poRepo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));
        if ("COMPLETED".equals(po.getStatus()) || "CANCELLED".equals(po.getStatus())) {
            throw AppException.badRequest("Cannot cancel a completed or cancelled order");
        }
        po.setStatus("CANCELLED");
        po.setUpdatedAt(Instant.now());
        poRepo.save(po);
        return toPoResponse(po);
    }

    @Transactional
    @Auditable(entityType = "PURCHASE_ORDER", action = "CLOSE")
    public PurchaseOrderResponse close(UUID id) {
        PurchaseOrder po = poRepo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));
        if (!"PARTIALLY_RECEIVED".equals(po.getStatus())) {
            throw AppException.badRequest("Only partially received orders can be closed");
        }
        po.setStatus("COMPLETED");
        po.setUpdatedAt(Instant.now());
        poRepo.save(po);
        return toPoResponse(po);
    }

    // ===== Goods Receipt =====

    @Transactional
    @Auditable(entityType = "PURCHASE_ORDER", action = "RECEIVE")
    public GoodsReceipt receive(UUID poId, ReceiveGoodsRequest req) {
        UUID businessId = ctx().getBusinessId();

        PurchaseOrder po = poRepo.findByIdAndBusinessId(poId, businessId)
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));

        if ("CANCELLED".equals(po.getStatus()) || "COMPLETED".equals(po.getStatus())) {
            throw AppException.badRequest("Cannot receive against this order status");
        }

        String receiptNumber = generateNumber("GR", businessId);

        GoodsReceipt gr = GoodsReceipt.builder()
            .id(UUID.randomUUID())
            .businessId(businessId)
            .branchId(req.branchId())
            .purchaseOrderId(poId)
            .receiptNumber(receiptNumber)
            .receivedDate(req.receivedDate())
            .receivedBy(ctx().getUserId())
            .notes(req.notes())
            .createdAt(Instant.now())
            .build();
        grRepo.save(gr);

        for (ReceiveItemRequest item : req.items()) {
            PurchaseOrderItem poi = poiRepo.findById(item.purchaseOrderItemId())
                .orElseThrow(() -> AppException.notFound("Purchase order item not found"));

            BigDecimal newReceived = poi.getReceivedQuantity().add(item.receivedQuantity());
            if (newReceived.compareTo(poi.getOrderedQuantity()) > 0) {
                throw AppException.badRequest("Received quantity exceeds ordered quantity");
            }

            // Verify batch belongs to this business and branch
            Batch batch = batchRepository.findByIdAndBusinessIdAndBranchId(
                    item.batchId(), businessId, req.branchId())
                .orElseThrow(() -> AppException.notFound("Batch not found"));

            GoodsReceiptItem gri = GoodsReceiptItem.builder()
                .id(UUID.randomUUID())
                .goodsReceiptId(gr.getId())
                .purchaseOrderItemId(poi.getId())
                .productId(poi.getProductId())
                .batchId(batch.getId())
                .receivedQuantity(item.receivedQuantity())
                .unitCost(item.unitCost())
                .build();
            griRepo.save(gri);

            // Call InventoryService.stockIn — adds stock to the batch
            StockInRequest stockIn = new StockInRequest(
                UUID.randomUUID(),
                req.branchId(),
                batch.getId(),
                item.receivedQuantity(),
                item.unitCost(),
                "Purchase receipt: " + receiptNumber
            );
            inventoryService.stockIn(stockIn);

            poi.setReceivedQuantity(newReceived);
            poiRepo.save(poi);
        }

        // Update PO status
        List<PurchaseOrderItem> allItems = poiRepo.findByPurchaseOrderId(poId);
        boolean allReceived = allItems.stream()
            .allMatch(i -> i.getReceivedQuantity().compareTo(i.getOrderedQuantity()) == 0);
        boolean anyReceived = allItems.stream()
            .anyMatch(i -> i.getReceivedQuantity().signum() > 0);

        if (allReceived) {
            po.setStatus("COMPLETED");
        } else if (anyReceived) {
            po.setStatus("PARTIALLY_RECEIVED");
        }
        po.setUpdatedAt(Instant.now());
        poRepo.save(po);

        return gr;
    }

    // ===== Supplier Invoice =====

    @Transactional
    @Auditable(entityType = "SUPPLIER_INVOICE", action = "ATTACH")
    public SupplierInvoice attachInvoice(UUID poId, SupplierInvoiceRequest req) {
        UUID businessId = ctx().getBusinessId();
        PurchaseOrder po = poRepo.findByIdAndBusinessId(poId, businessId)
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));

        if (siRepo.existsByBusinessIdAndSupplierIdAndInvoiceNumber(
                businessId, po.getSupplierId(), req.invoiceNumber())) {
            throw AppException.conflict("Invoice number already exists for this supplier");
        }

        SupplierInvoice si = SupplierInvoice.builder()
            .id(UUID.randomUUID())
            .businessId(businessId)
            .supplierId(po.getSupplierId())
            .purchaseOrderId(poId)
            .invoiceNumber(req.invoiceNumber())
            .invoiceDate(req.invoiceDate())
            .amount(req.amount())
            .documentRef(req.documentRef())
            .status("PENDING")
            .createdAt(Instant.now())
            .build();
        siRepo.save(si);
        return si;
    }

    // ===== Purchase Return =====

    @Transactional
    @Auditable(entityType = "PURCHASE_RETURN", action = "CREATE")
    public PurchaseReturnResponse createReturn(PurchaseReturnRequest req) {
        UUID businessId = ctx().getBusinessId();
        PurchaseOrder po = poRepo.findByIdAndBusinessId(req.purchaseOrderId(), businessId)
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));

        PurchaseReturn pr = PurchaseReturn.builder()
            .id(UUID.randomUUID())
            .businessId(businessId)
            .branchId(req.branchId())
            .supplierId(po.getSupplierId())
            .purchaseOrderId(req.purchaseOrderId())
            .returnNumber(generateNumber("PR", businessId))
            .returnDate(LocalDate.now())
            .status("DRAFT")
            .reason(req.reason())
            .createdBy(ctx().getUserId())
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
        prRepo.save(pr);

        for (PurchaseReturnItemRequest item : req.items()) {
            PurchaseReturnItem pri = PurchaseReturnItem.builder()
                .id(UUID.randomUUID())
                .purchaseReturnId(pr.getId())
                .productId(item.productId())
                .batchId(item.batchId())
                .quantity(item.quantity())
                .unitCost(item.unitCost())
                .build();
            priRepo.save(pri);
        }

        return toPrResponse(pr);
    }

    @Transactional
    @Auditable(entityType = "PURCHASE_RETURN", action = "SUBMIT")
    public PurchaseReturnResponse submitReturn(UUID id) {
        PurchaseReturn pr = prRepo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Purchase return not found"));
        if (!"DRAFT".equals(pr.getStatus())) {
            throw AppException.badRequest("Only draft returns can be submitted");
        }
        pr.setStatus("SUBMITTED");
        pr.setUpdatedAt(Instant.now());
        prRepo.save(pr);
        return toPrResponse(pr);
    }

    // ===== Helpers =====

    private String generateNumber(String prefix, UUID businessId) {
        return prefix + "-" + System.currentTimeMillis() % 100000;
    }

    private PurchaseOrderResponse toPoResponse(PurchaseOrder po) {
        List<PurchaseOrderItem> items = poiRepo.findByPurchaseOrderId(po.getId());
        return new PurchaseOrderResponse(
            po.getId(), po.getBranchId(), po.getSupplierId(),
            po.getOrderNumber(), po.getStatus(), po.getOrderDate(),
            po.getExpectedDelivery(), po.getNotes(),
            items.stream().map(i -> new PurchaseOrderItemResponse(
                i.getId(), i.getProductId(), i.getOrderedQuantity(),
                i.getReceivedQuantity(), i.getUnitPrice())).toList()
        );
    }

    private PurchaseReturnResponse toPrResponse(PurchaseReturn pr) {
        List<PurchaseReturnItem> items = priRepo.findByPurchaseReturnId(pr.getId());
        return new PurchaseReturnResponse(
            pr.getId(), pr.getBranchId(), pr.getSupplierId(),
            pr.getPurchaseOrderId(), pr.getReturnNumber(),
            pr.getReturnDate(), pr.getStatus(), pr.getReason(),
            items.stream().map(i -> new PurchaseReturnItemResponse(
                i.getId(), i.getProductId(), i.getBatchId(),
                i.getQuantity(), i.getUnitCost())).toList()
        );
    }
    
    public SupplierInvoice getSupplierInvoice(UUID poId, UUID invoiceId) {
        UUID businessId = ctx().getBusinessId();

        PurchaseOrder po = poRepo.findByIdAndBusinessId(poId, businessId)
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));

        return siRepo.findById(invoiceId)
            .filter(inv -> inv.getPurchaseOrderId().equals(poId))
            .orElseThrow(() -> AppException.notFound("Supplier invoice not found"));
    }
}