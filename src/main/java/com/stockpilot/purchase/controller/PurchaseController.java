package com.stockpilot.purchase.controller;

import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.response.ApiResponse;
import com.stockpilot.common.storage.CloudinaryStorageService;
import com.stockpilot.purchase.dto.*;
import com.stockpilot.purchase.entity.GoodsReceipt;
import com.stockpilot.purchase.entity.SupplierInvoice;
import com.stockpilot.purchase.service.PurchaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService service;
    private final CloudinaryStorageService cloudinaryStorageService;

    // Purchase Orders
    @GetMapping("/purchase-orders")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<Page<PurchaseOrderResponse>> list(
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok(service.list(pageable));
    }

    @GetMapping("/purchase-orders/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<PurchaseOrderResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping("/purchase-orders")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<PurchaseOrderResponse> create(
            @Valid @RequestBody CreatePurchaseOrderRequest req) {
        return ApiResponse.ok("Purchase order created", service.create(req));
    }

    @PostMapping("/purchase-orders/{id}/submit")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<PurchaseOrderResponse> submit(@PathVariable UUID id) {
        return ApiResponse.ok("Order submitted", service.submit(id));
    }

    @PostMapping("/purchase-orders/{id}/receive")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','INVENTORY_STAFF')")
    public ApiResponse<GoodsReceipt> receive(
            @PathVariable UUID id,
            @Valid @RequestBody ReceiveGoodsRequest req) {
        return ApiResponse.ok("Goods received", service.receive(id, req));
    }

    @PostMapping("/purchase-orders/{id}/close")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<PurchaseOrderResponse> close(@PathVariable UUID id) {
        return ApiResponse.ok("Order closed", service.close(id));
    }

    @PostMapping("/purchase-orders/{id}/cancel")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<PurchaseOrderResponse> cancel(@PathVariable UUID id) {
        return ApiResponse.ok("Order cancelled", service.cancel(id));
    }

    @PostMapping("/purchase-orders/{id}/supplier-invoices")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<SupplierInvoice> attachInvoice(
            @PathVariable UUID id,
            @Valid @RequestBody SupplierInvoiceRequest req) {
        return ApiResponse.ok("Invoice attached", service.attachInvoice(id, req));
    }

    // Purchase Returns
    @PostMapping("/purchase-returns")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<PurchaseReturnResponse> createReturn(
            @Valid @RequestBody PurchaseReturnRequest req) {
        return ApiResponse.ok("Purchase return created", service.createReturn(req));
    }

    @PostMapping("/purchase-returns/{id}/submit")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<PurchaseReturnResponse> submitReturn(@PathVariable UUID id) {
        return ApiResponse.ok("Return submitted", service.submitReturn(id));
    }
    
    @GetMapping("/purchase-orders/{id}/supplier-invoices/{invoiceId}/download")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<Map<String, String>> downloadSupplierInvoice(
            @PathVariable UUID id,
            @PathVariable UUID invoiceId) {

        SupplierInvoice invoice = service.getSupplierInvoice(id, invoiceId);
        if (invoice.getDocumentRef() == null) {
            throw AppException.notFound("Invoice document not found");
        }

        String url = cloudinaryStorageService.generateDownloadUrl(invoice.getDocumentRef());
        return ApiResponse.ok(Map.of(
            "downloadUrl", url,
            "expiresInMinutes", "15"
        ));
    }
}
