package com.stockpilot.payment.dto;

import java.util.UUID;

public record InitiatePaymentResponse(
	    UUID paymentTransactionId,
	    String provider,
	    String providerOrderId,
	    String status
	) {}
