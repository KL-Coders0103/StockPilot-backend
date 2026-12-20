package com.stockpilot.payment.dto;

import jakarta.validation.constraints.NotBlank;

public record PaymentGatewayConfigRequest(
	    @NotBlank String provider,
	    @NotBlank String apiKeyRef,
	    @NotBlank String webhookSecretRef,
	    Boolean isActive
	) {}
