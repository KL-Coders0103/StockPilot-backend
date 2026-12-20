package com.stockpilot.payment.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockpilot.payment.entity.PaymentGatewayConfig;

public interface PaymentGatewayConfigRepository extends JpaRepository<PaymentGatewayConfig, UUID> {
    List<PaymentGatewayConfig> findByBusinessId(UUID businessId);
    Optional<PaymentGatewayConfig> findByIdAndBusinessId(UUID id, UUID businessId);
    Optional<PaymentGatewayConfig> findByBusinessIdAndProvider(UUID businessId, String provider);
}
