package com.stockpilot.sales.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentResponse(
	    UUID id, String method, String status, BigDecimal amount, String gatewayReference
	) {}
