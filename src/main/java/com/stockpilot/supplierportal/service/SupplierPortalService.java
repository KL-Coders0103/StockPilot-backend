package com.stockpilot.supplierportal.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.PortalContext;
import com.stockpilot.purchase.entity.PurchaseOrder;
import com.stockpilot.purchase.entity.PurchaseOrderItem;
import com.stockpilot.purchase.entity.SupplierInvoice;
import com.stockpilot.purchase.repository.PurchaseOrderItemRepository;
import com.stockpilot.purchase.repository.PurchaseOrderRepository;
import com.stockpilot.purchase.repository.SupplierInvoiceRepository;
import com.stockpilot.supplierportal.dto.*;
import com.stockpilot.supplierportal.entity.DeliveryUpdate;
import com.stockpilot.supplierportal.entity.SupplierNotification;
import com.stockpilot.supplierportal.entity.SupplierPortalUser;
import com.stockpilot.supplierportal.repository.DeliveryUpdateRepository;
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
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplierPortalService {

    private final SupplierPortalUserRepository supplierUserRepo;
    private final PurchaseOrderRepository poRepo;
    private final PurchaseOrderItemRepository poiRepo;
    private final SupplierInvoiceRepository invoiceRepo;
    private final DeliveryUpdateRepository deliveryUpdateRepo;
    private final SupplierNotificationRepository supplierNotificationRepo;

    private PortalContext ctx() {
        return (PortalContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
    }

    // ===== Profile =====

    public SupplierProfileResponse getProfile() {
        PortalContext ctx = ctx();
        SupplierPortalUser user = supplierUserRepo.findById(ctx.getPortalUserId())
            .orElseThrow(() -> AppException.notFound("Supplier user not found"));
        return new SupplierProfileResponse(
            user.getId(), user.getName(), user.getEmail(), user.getStatus()
        );
    }

    @Transactional
    @Auditable(entityType = "SUPPLIER_PORTAL", action = "UPDATE_PROFILE")
    public SupplierProfileResponse updateProfile(UpdateProfileRequest req) {
        PortalContext ctx = ctx();
        SupplierPortalUser user = supplierUserRepo.findById(ctx.getPortalUserId())
            .orElseThrow(() -> AppException.notFound("Supplier user not found"));
        if (req.name() != null && !req.name().isBlank()) {
            user.setName(req.name());
        }
        supplierUserRepo.save(user);
        return new SupplierProfileResponse(
            user.getId(), user.getName(), user.getEmail(), user.getStatus()
        );
    }

    // ===== Purchase Orders =====

    public Page<SupplierPurchaseOrderResponse> listPurchaseOrders(Pageable pageable) {
        PortalContext ctx = ctx();
        UUID supplierId = ctx.getSupplierId();

        return poRepo.findByBusinessIdAndSupplierId(
                ctx.getBusinessId(), supplierId, pageable)
            .map(this::toPoResponse);
    }

    public SupplierPurchaseOrderResponse getPurchaseOrder(UUID id) {
        PortalContext ctx = ctx();
        PurchaseOrder po = poRepo.findByIdAndBusinessId(id, ctx.getBusinessId())
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));

        if (!po.getSupplierId().equals(ctx.getSupplierId())) {
            throw AppException.forbidden("Access denied");
        }
        return toPoResponse(po);
    }

    @Transactional
    @Auditable(entityType = "PURCHASE_ORDER", action = "ACKNOWLEDGE")
    public SupplierPurchaseOrderResponse acknowledge(UUID poId, AcknowledgeRequest req) {
        PortalContext ctx = ctx();
        PurchaseOrder po = poRepo.findByIdAndBusinessId(poId, ctx.getBusinessId())
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));

        if (!po.getSupplierId().equals(ctx.getSupplierId())) {
            throw AppException.forbidden("Access denied");
        }

        // Set acknowledgment fields
        po.setAcknowledgedAt(Instant.now());
        po.setAcknowledgedBy(ctx.getPortalUserId());

        if (req.expectedDelivery() != null) {
            po.setExpectedDelivery(req.expectedDelivery());
        }
        po.setUpdatedAt(Instant.now());
        poRepo.save(po);

        return toPoResponse(po);
    }

    @Transactional
    @Auditable(entityType = "PURCHASE_ORDER", action = "DELIVERY_UPDATE")
    public SupplierPurchaseOrderResponse deliveryUpdate(UUID poId, DeliveryUpdateRequest req) {
        PortalContext ctx = ctx();
        PurchaseOrder po = poRepo.findByIdAndBusinessId(poId, ctx.getBusinessId())
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));

        if (!po.getSupplierId().equals(ctx.getSupplierId())) {
            throw AppException.forbidden("Access denied");
        }

        // Save delivery update in delivery_updates table
        DeliveryUpdate du = DeliveryUpdate.builder()
            .id(UUID.randomUUID())
            .businessId(ctx.getBusinessId())
            .purchaseOrderId(poId)
            .supplierPortalUserId(ctx.getPortalUserId())
            .message(req.message())
            .createdAt(Instant.now())
            .build();
        deliveryUpdateRepo.save(du);

        return toPoResponse(po);
    }

    // ===== Invoice Upload =====

    @Transactional
    @Auditable(entityType = "SUPPLIER_INVOICE", action = "UPLOAD")
    public SupplierInvoice uploadInvoice(UUID poId, String invoiceNumber,
                                         LocalDate invoiceDate, BigDecimal amount,
                                         String documentRef) {
        PortalContext ctx = ctx();
        PurchaseOrder po = poRepo.findByIdAndBusinessId(poId, ctx.getBusinessId())
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));

        if (!po.getSupplierId().equals(ctx.getSupplierId())) {
            throw AppException.forbidden("Access denied");
        }

        // Check duplicate invoice number
        if (invoiceRepo.existsByBusinessIdAndSupplierIdAndInvoiceNumber(
                ctx.getBusinessId(), ctx.getSupplierId(), invoiceNumber)) {
            throw AppException.conflict("Invoice number already exists for this supplier");
        }

        SupplierInvoice invoice = SupplierInvoice.builder()
            .id(UUID.randomUUID())
            .businessId(ctx.getBusinessId())
            .supplierId(ctx.getSupplierId())
            .purchaseOrderId(poId)
            .invoiceNumber(invoiceNumber)
            .invoiceDate(invoiceDate)
            .amount(amount)
            .documentRef(documentRef)
            .status("PENDING")
            .createdAt(Instant.now())
            .build();
        invoiceRepo.save(invoice);
        return invoice;
    }

    public List<SupplierInvoice> listInvoices(UUID poId) {
        PortalContext ctx = ctx();
        PurchaseOrder po = poRepo.findByIdAndBusinessId(poId, ctx.getBusinessId())
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));

        if (!po.getSupplierId().equals(ctx.getSupplierId())) {
            throw AppException.forbidden("Access denied");
        }

        return invoiceRepo.findByPurchaseOrderId(poId);
    }
    
    public SupplierInvoice getInvoice(UUID poId, UUID invoiceId) {
        PortalContext ctx = ctx();
        PurchaseOrder po = poRepo.findByIdAndBusinessId(poId, ctx.getBusinessId())
            .orElseThrow(() -> AppException.notFound("Purchase order not found"));

        if (!po.getSupplierId().equals(ctx.getSupplierId())) {
            throw AppException.forbidden("Access denied");
        }

        return invoiceRepo.findById(invoiceId)
            .filter(inv -> inv.getPurchaseOrderId().equals(poId))
            .orElseThrow(() -> AppException.notFound("Invoice not found"));
    }

    // ===== Helper =====

    private SupplierPurchaseOrderResponse toPoResponse(PurchaseOrder po) {
        List<PurchaseOrderItem> items = poiRepo.findByPurchaseOrderId(po.getId());
        return new SupplierPurchaseOrderResponse(
            po.getId(), po.getOrderNumber(), po.getStatus(),
            po.getOrderDate(), po.getExpectedDelivery(), po.getNotes(),
            items.stream().map(i -> new SupplierPoItemResponse(
                i.getId(), i.getProductId(), null,
                i.getOrderedQuantity(), i.getReceivedQuantity(),
                i.getUnitPrice())).toList()
        );
    }
    
 // ===== Notifications =====

    public Page<SupplierNotificationResponse> listNotifications(Pageable pageable) {
        PortalContext ctx = ctx();
        return supplierNotificationRepo
            .findByBusinessIdAndSupplierPortalUserIdOrderByCreatedAtDesc(
                ctx.getBusinessId(), ctx.getPortalUserId(), pageable)
            .map(n -> new SupplierNotificationResponse(
                n.getId(), n.getPurchaseOrderId(), n.getType(),
                n.getTitle(), n.getMessage(), n.isRead(), n.getCreatedAt()));
    }

    public long unreadNotificationCount() {
        PortalContext ctx = ctx();
        return supplierNotificationRepo
            .countByBusinessIdAndSupplierPortalUserIdAndReadFalse(
                ctx.getBusinessId(), ctx.getPortalUserId());
    }

    @Transactional
    public void markNotificationRead(UUID id) {
        PortalContext ctx = ctx();
        SupplierNotification n = supplierNotificationRepo
            .findByIdAndBusinessIdAndSupplierPortalUserId(
                id, ctx.getBusinessId(), ctx.getPortalUserId())
            .orElseThrow(() -> AppException.notFound("Notification not found"));
        if (!n.isRead()) {
            n.setRead(true);
            n.setReadAt(Instant.now());
            supplierNotificationRepo.save(n);
        }
    }
}