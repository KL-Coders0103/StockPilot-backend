package com.stockpilot.payment.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockpilot.payment.entity.PaymentWebhookEvent;

public interface PaymentWebhookEventRepository extends JpaRepository<PaymentWebhookEvent, UUID> {
    Optional<PaymentWebhookEvent> findByProviderAndProviderEventId(String provider, String providerEventId);
    boolean existsByProviderAndProviderEventId(String provider, String providerEventId);
}
