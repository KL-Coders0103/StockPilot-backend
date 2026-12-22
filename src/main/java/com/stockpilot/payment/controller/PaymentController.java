package com.stockpilot.payment.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.stockpilot.common.response.ApiResponse;
import com.stockpilot.payment.dto.InitiatePaymentRequest;
import com.stockpilot.payment.dto.InitiatePaymentResponse;
import com.stockpilot.payment.dto.PaymentGatewayConfigRequest;
import com.stockpilot.payment.dto.PaymentGatewayConfigResponse;
import com.stockpilot.payment.dto.PaymentTransactionResponse;
import com.stockpilot.payment.dto.RefundRequest;
import com.stockpilot.payment.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    // ===== Initiate / List / Get =====

    @PostMapping("/payments/gateway/initiate")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')")
    public ApiResponse<InitiatePaymentResponse> initiate(
            @Valid @RequestBody InitiatePaymentRequest req) {
        return ApiResponse.ok("Payment initiated", service.initiate(req));
    }

    @GetMapping("/payments/gateway/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')")
    public ApiResponse<PaymentTransactionResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping("/payments/gateway/{id}/refund")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<PaymentTransactionResponse> refund(
            @PathVariable UUID id,
            @Valid @RequestBody RefundRequest req) {
        return ApiResponse.ok("Refund initiated", service.refund(id, req));
    }

    @GetMapping("/payments")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<Page<PaymentTransactionResponse>> list(
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok(service.list(pageable));
    }

    @GetMapping("/payments/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<PaymentTransactionResponse> getTxn(@PathVariable UUID id) {
        return ApiResponse.ok(service.get(id));
    }

    // ===== Webhook =====

    @PostMapping("/payments/webhooks/{provider}")
    public ResponseEntity<String> webhook(
            @PathVariable String provider,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature,
            @RequestHeader(value = "X-Razorpay-Event-Id", required = false) String eventId,
            @RequestBody String payload) {

        if (!"RAZORPAY".equals(provider)) {
            return ResponseEntity.badRequest().body("Unsupported provider");
        }

        // eventId — agar header mein nahi, toh payload se extract karo
        String eventIdFinal = eventId != null ? eventId : UUID.randomUUID().toString();

        // TODO: parse eventType from payload
        service.handleWebhook(provider, eventIdFinal, "payment.captured", payload, signature);
        return ResponseEntity.ok("OK");
    }

    // ===== Gateway Configs =====

    @GetMapping("/payment-gateway-configs")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<List<PaymentGatewayConfigResponse>> listConfigs() {
        return ApiResponse.ok(service.listConfigs());
    }

    @PostMapping("/payment-gateway-configs")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<PaymentGatewayConfigResponse> saveConfig(
            @Valid @RequestBody PaymentGatewayConfigRequest req) {
        return ApiResponse.ok("Config saved", service.saveConfig(req));
    }

    @DeleteMapping("/payment-gateway-configs/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<Void> deleteConfig(@PathVariable UUID id) {
        service.deleteConfig(id);
        return ApiResponse.ok("Config deleted", null);
    }
}
