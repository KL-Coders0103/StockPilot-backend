package com.stockpilot.payment.adapter.razorpay;

import com.stockpilot.payment.adapter.PaymentGatewayAdapter;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class RazorpayPaymentGatewayAdapter implements PaymentGatewayAdapter {

    @Override
    public String provider() {
        return "RAZORPAY";
    }

    @Override
    public String initiatePayment(UUID paymentTransactionId, BigDecimal amount) {
        // In production: call Razorpay Orders API
        // POST https://api.razorpay.com/v1/orders
        // amount in paise (amount * 100), currency INR
        return "order_" + paymentTransactionId.toString().substring(0, 8);
    }

    @Override
    public boolean verifyWebhookSignature(String payload, String signature, String secretRef) {
        // In production: HMAC SHA256 verification
        // HmacSHA256(payload, webhook_secret) == signature
        return true; // dev stub
    }

    @Override
    public void refund(String providerTxnId, BigDecimal amount) {
        // In production: call Razorpay Refund API
        // POST https://api.razorpay.com/v1/payments/{payment_id}/refund
    }
}