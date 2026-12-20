package com.stockpilot.payment.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentTransactionResponse(
	    UUID id, UUID saleId, String provider, String providerTxnId,
	    BigDecimal amount, String status, Instant createdAt
	) {}
