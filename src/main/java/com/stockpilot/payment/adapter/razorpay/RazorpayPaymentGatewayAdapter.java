package com.stockpilot.payment.adapter.razorpay;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.payment.adapter.PaymentGatewayAdapter;
import com.stockpilot.payment.config.RazorpayConfig;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RazorpayPaymentGatewayAdapter implements PaymentGatewayAdapter {

    private final RazorpayConfig config;

    @Override
    public String provider() {
        return "RAZORPAY";
    }

    @Override
    public String initiatePayment(UUID paymentTransactionId, BigDecimal amount) {
        try {
            RazorpayClient client = new RazorpayClient(config.getKeyId(), config.getKeySecret());

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amount.multiply(BigDecimal.valueOf(100)).intValue()); // paise
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", paymentTransactionId.toString());

            Order order = client.orders.create(orderRequest);
            return order.get("id");

        } catch (RazorpayException e) {
            throw AppException.badRequest("Razorpay order creation failed: " + e.getMessage());
        }
    }

    @Override
    public boolean verifyWebhookSignature(String payload, String signature, String secretRef) {
        try {
            // secretRef yahan webhook secret hai
            return Utils.verifyWebhookSignature(payload, signature, config.getWebhookSecret());
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void refund(String providerTxnId, BigDecimal amount) {
        try {
            RazorpayClient client = new RazorpayClient(config.getKeyId(), config.getKeySecret());

            JSONObject refundRequest = new JSONObject();
            refundRequest.put("amount", amount.multiply(BigDecimal.valueOf(100)).intValue());

            client.payments.refund(providerTxnId, refundRequest);

        } catch (RazorpayException e) {
            throw AppException.badRequest("Razorpay refund failed: " + e.getMessage());
        }
    }
}