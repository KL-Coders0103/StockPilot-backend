package com.stockpilot.payment.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.*;

public record InitiatePaymentRequest(
	    @NotNull UUID saleId,
	    @NotBlank String provider,        
	    @NotNull @DecimalMin("0.01") BigDecimal amount,
	    @NotBlank String idempotencyKey
	) {}
