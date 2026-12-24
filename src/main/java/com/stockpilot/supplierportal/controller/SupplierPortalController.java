package com.stockpilot.supplierportal.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.response.ApiResponse;
import com.stockpilot.common.storage.CloudinaryStorageService;
import com.stockpilot.purchase.entity.SupplierInvoice;
import com.stockpilot.supplierportal.dto.AcknowledgeRequest;
import com.stockpilot.supplierportal.dto.DeliveryUpdateRequest;
import com.stockpilot.supplierportal.dto.SupplierNotificationResponse;
import com.stockpilot.supplierportal.dto.SupplierProfileResponse;
import com.stockpilot.supplierportal.dto.SupplierPurchaseOrderResponse;
import com.stockpilot.supplierportal.dto.UpdateProfileRequest;
import com.stockpilot.supplierportal.service.SupplierPortalService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/supplier-portal")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPPLIER_PORTAL')")
public class SupplierPortalController {

    private final SupplierPortalService service;
    private final CloudinaryStorageService cloudinaryStorageService;

    // ===== Profile =====

    @GetMapping("/me")
    public ApiResponse<SupplierProfileResponse> getProfile() {
        return ApiResponse.ok(service.getProfile());
    }

    @PatchMapping("/me")
    public ApiResponse<SupplierProfileResponse> updateProfile(
            @RequestBody UpdateProfileRequest req) {
        return ApiResponse.ok("Profile updated", service.updateProfile(req));
    }

    // ===== Purchase Orders =====

    @GetMapping("/purchase-orders")
    public ApiResponse<Page<SupplierPurchaseOrderResponse>> listPurchaseOrders(
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok(service.listPurchaseOrders(pageable));
    }

    @GetMapping("/purchase-orders/{id}")
    public ApiResponse<SupplierPurchaseOrderResponse> getPurchaseOrder(
            @PathVariable UUID id) {
        return ApiResponse.ok(service.getPurchaseOrder(id));
    }

    @PostMapping("/purchase-orders/{id}/acknowledge")
    public ApiResponse<SupplierPurchaseOrderResponse> acknowledge(
            @PathVariable UUID id,
            @RequestBody AcknowledgeRequest req) {
        return ApiResponse.ok("PO acknowledged", service.acknowledge(id, req));
    }

    @PostMapping("/purchase-orders/{id}/delivery-update")
    public ApiResponse<SupplierPurchaseOrderResponse> deliveryUpdate(
            @PathVariable UUID id,
            @RequestBody DeliveryUpdateRequest req) {
        return ApiResponse.ok("Delivery update recorded", service.deliveryUpdate(id, req));
    }

    // ===== Invoice Upload =====

    @PostMapping("/purchase-orders/{id}/invoices")
    public ApiResponse<SupplierInvoice> uploadInvoice(
            @PathVariable UUID id,
            @RequestPart("file") MultipartFile file,
            @RequestParam String invoiceNumber,
            @RequestParam(required = false) String invoiceDate,
            @RequestParam BigDecimal amount) {

        // File validation
        if (file == null || file.isEmpty()) {
            throw AppException.badRequest("Invoice file is required");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.equals("application/pdf")) {
            throw AppException.badRequest("Only PDF invoices are allowed");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw AppException.badRequest("File size must be less than 5MB");
        }

        // Upload to Cloudinary
        String documentRef = cloudinaryStorageService.upload("invoices", file, id);

        LocalDate parsedDate = invoiceDate != null ? LocalDate.parse(invoiceDate) : null;

        SupplierInvoice invoice = service.uploadInvoice(
            id, invoiceNumber, parsedDate, amount, documentRef
        );
        return ApiResponse.ok("Invoice uploaded", invoice);
    }
    
    @GetMapping("/purchase-orders/{id}/invoices/{invoiceId}/download")
    public ApiResponse<Map<String, String>> downloadInvoice(
            @PathVariable UUID id,
            @PathVariable UUID invoiceId) {

        SupplierInvoice invoice = service.getInvoice(id, invoiceId);
        if (invoice.getDocumentRef() == null) {
            throw AppException.notFound("Invoice document not found");
        }

        String url = cloudinaryStorageService.generateDownloadUrl(invoice.getDocumentRef());
        return ApiResponse.ok(Map.of(
            "downloadUrl", url,
            "expiresInMinutes", "15"
        ));
    }

    @GetMapping("/purchase-orders/{id}/invoices")
    public ApiResponse<List<SupplierInvoice>> listInvoices(@PathVariable UUID id) {
        return ApiResponse.ok(service.listInvoices(id));
    }

 // ===== Notifications =====

    @GetMapping("/notifications")
    public ApiResponse<Page<SupplierNotificationResponse>> listNotifications(
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok(service.listNotifications(pageable));
    }

    @GetMapping("/notifications/unread-count")
    public ApiResponse<Long> unreadNotificationCount() {
        return ApiResponse.ok(service.unreadNotificationCount());
    }

    @PatchMapping("/notifications/{id}/read")
    public ApiResponse<Void> markNotificationRead(@PathVariable UUID id) {
        service.markNotificationRead(id);
        return ApiResponse.ok("Notification marked as read", null);
    }
}