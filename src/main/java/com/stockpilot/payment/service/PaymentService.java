package com.stockpilot.payment.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;
import com.stockpilot.payment.adapter.PaymentGatewayAdapter;
import com.stockpilot.payment.dto.*;
import com.stockpilot.payment.entity.*;
import com.stockpilot.payment.repository.*;
import lombok.RequiredArgsConstructor;

import org.cloudinary.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentTransactionRepository txnRepo;
    private final PaymentGatewayConfigRepository configRepo;
    private final PaymentWebhookEventRepository webhookRepo;
    private final List<PaymentGatewayAdapter> adapters;

    private TenantContext ctx() {
        return (TenantContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
    }

    private PaymentGatewayAdapter adapterFor(String provider) {
        return adapters.stream()
            .filter(a -> a.provider().equals(provider))
            .findFirst()
            .orElseThrow(() -> AppException.badRequest("Unsupported provider: " + provider));
    }

    // ===== Initiate Payment =====

    @Transactional
    @Auditable(entityType = "PAYMENT_TRANSACTION", action = "INITIATE")
    public InitiatePaymentResponse initiate(InitiatePaymentRequest req) {
        UUID businessId = ctx().getBusinessId();

        // Idempotency check
        Optional<PaymentTransaction> existing = txnRepo.findByIdempotencyKey(req.idempotencyKey());
        if (existing.isPresent()) {
            PaymentTransaction t = existing.get();
            return new InitiatePaymentResponse(
                t.getId(), t.getProvider(), t.getProviderTxnId(), t.getStatus()
            );
        }

        PaymentGatewayAdapter adapter = adapterFor(req.provider());

        PaymentTransaction txn = PaymentTransaction.builder()
            .id(UUID.randomUUID())
            .businessId(businessId)
            .saleId(req.saleId())
            .provider(req.provider())
            .amount(req.amount())
            .status("CREATED")
            .idempotencyKey(req.idempotencyKey())
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
        txnRepo.save(txn);

        String providerOrderId = adapter.initiatePayment(txn.getId(), req.amount());
        txn.setProviderTxnId(providerOrderId);
        txn.setStatus("PENDING");
        txn.setUpdatedAt(Instant.now());
        txnRepo.save(txn);

        return new InitiatePaymentResponse(
            txn.getId(), txn.getProvider(), providerOrderId, txn.getStatus()
        );
    }

    // ===== Webhook =====

    @Transactional
    @Auditable(entityType = "PAYMENT_WEBHOOK", action = "PROCESS")
    public void handleWebhook(String provider, String eventId, String eventType,
                              String payload, String signature) {
        PaymentGatewayAdapter adapter = adapterFor(provider);

        // Idempotency — duplicate event ignore
        if (webhookRepo.existsByProviderAndProviderEventId(provider, eventId)) {
            return;
        }

        // Verify signature — raw payload pe
        if (!adapter.verifyWebhookSignature(payload, signature, null)) {
            throw AppException.unauthorized("Invalid webhook signature");
        }

        // Store raw payload
        PaymentWebhookEvent event = PaymentWebhookEvent.builder()
            .id(UUID.randomUUID())
            .businessId(UUID.randomUUID())  // TODO: extract from payload
            .provider(provider)
            .providerEventId(eventId)
            .eventType(eventType)
            .payload(payload)
            .processed(false)
            .receivedAt(Instant.now())
            .build();
        webhookRepo.save(event);

        // Parse payload — event type ke hisaab se
        try {
            JSONObject json = new JSONObject(payload);
            JSONObject payloadObj = json.getJSONObject("payload");
            JSONObject paymentObj = payloadObj.getJSONObject("payment").getJSONObject("entity");

            String providerTxnId = paymentObj.getString("order_id");
            String paymentStatus = paymentObj.getString("status");

            // Find payment transaction by provider_txn_id
            // (order_id = provider_txn_id jo initiate() mein save kiya tha)
            PaymentTransaction txn = txnRepo.findAll().stream()
                .filter(t -> providerTxnId.equals(t.getProviderTxnId()))
                .findFirst()
                .orElse(null);

            if (txn != null) {
                if ("captured".equals(paymentStatus)) {
                    txn.setStatus("PAID");
                } else if ("failed".equals(paymentStatus)) {
                    txn.setStatus("FAILED");
                }
                txn.setUpdatedAt(Instant.now());
                txnRepo.save(txn);
            }

        } catch (Exception e) {
            // log error — webhook event already stored
        }

        event.setProcessed(true);
        webhookRepo.save(event);
    }

    // ===== Refund =====

    @Transactional
    @Auditable(entityType = "PAYMENT_TRANSACTION", action = "REFUND")
    public PaymentTransactionResponse refund(UUID txnId, RefundRequest req) {
        PaymentTransaction txn = txnRepo.findByIdAndBusinessId(txnId, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Payment transaction not found"));

        if (!"PAID".equals(txn.getStatus())) {
            throw AppException.badRequest("Only paid transactions can be refunded");
        }
        if (req.amount().compareTo(txn.getAmount()) > 0) {
            throw AppException.badRequest("Refund amount exceeds payment amount");
        }

        PaymentGatewayAdapter adapter = adapterFor(txn.getProvider());
        adapter.refund(txn.getProviderTxnId(), req.amount());

        txn.setStatus("REFUNDED");
        txn.setUpdatedAt(Instant.now());
        txnRepo.save(txn);

        return toResponse(txn);
    }

    // ===== List / Get =====

    public Page<PaymentTransactionResponse> list(Pageable pageable) {
        return txnRepo.findByBusinessId(ctx().getBusinessId(), pageable)
            .map(this::toResponse);
    }

    public PaymentTransactionResponse get(UUID id) {
        PaymentTransaction txn = txnRepo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Payment transaction not found"));
        return toResponse(txn);
    }

    // ===== Gateway Config =====

    public List<PaymentGatewayConfigResponse> listConfigs() {
        return configRepo.findByBusinessId(ctx().getBusinessId())
            .stream().map(this::toConfigResponse).toList();
    }

    @Transactional
    @Auditable(entityType = "PAYMENT_GATEWAY_CONFIG", action = "SAVE")
    public PaymentGatewayConfigResponse saveConfig(PaymentGatewayConfigRequest req) {
        UUID businessId = ctx().getBusinessId();
        Optional<PaymentGatewayConfig> existing =
            configRepo.findByBusinessIdAndProvider(businessId, req.provider());

        PaymentGatewayConfig config = existing.orElseGet(() ->
            PaymentGatewayConfig.builder()
                .id(UUID.randomUUID())
                .businessId(businessId)
                .provider(req.provider())
                .createdAt(Instant.now())
                .build()
        );
        config.setApiKeyRef(req.apiKeyRef());
        config.setWebhookSecretRef(req.webhookSecretRef());
        config.setIsActive(req.isActive() != null ? req.isActive() : true);
        config.setUpdatedAt(Instant.now());
        configRepo.save(config);
        return toConfigResponse(config);
    }

    @Transactional
    @Auditable(entityType = "PAYMENT_GATEWAY_CONFIG", action = "DELETE")
    public void deleteConfig(UUID id) {
        PaymentGatewayConfig config = configRepo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Gateway config not found"));
        configRepo.delete(config);
    }

    private PaymentTransactionResponse toResponse(PaymentTransaction t) {
        return new PaymentTransactionResponse(
            t.getId(), t.getSaleId(), t.getProvider(), t.getProviderTxnId(),
            t.getAmount(), t.getStatus(), t.getCreatedAt()
        );
    }

    private PaymentGatewayConfigResponse toConfigResponse(PaymentGatewayConfig c) {
        return new PaymentGatewayConfigResponse(
            c.getId(), c.getProvider(), c.getApiKeyRef(), c.getWebhookSecretRef(),
            c.getIsActive()
        );
    }
}