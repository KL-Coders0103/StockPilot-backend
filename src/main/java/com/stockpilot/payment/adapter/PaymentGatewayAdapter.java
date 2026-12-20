package com.stockpilot.payment.adapter;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentGatewayAdapter {

    String provider();

    /**
     * Create a payment intent/order at the provider.
     * Returns the provider's order ID.
     */
    String initiatePayment(UUID paymentTransactionId, BigDecimal amount);

    /**
     * Verify webhook signature.
     */
    boolean verifyWebhookSignature(String payload, String signature, String secretRef);

    /**
     * Refund a payment.
     */
    void refund(String providerTxnId, BigDecimal amount);
}