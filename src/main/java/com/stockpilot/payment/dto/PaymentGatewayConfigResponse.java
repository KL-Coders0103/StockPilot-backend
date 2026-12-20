package com.stockpilot.payment.dto;

import java.util.UUID;

public record PaymentGatewayConfigResponse(
	    UUID id, String provider, String apiKeyRef, String webhookSecretRef,
	    Boolean isActive
	) {}