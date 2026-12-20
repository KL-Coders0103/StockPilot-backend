package com.stockpilot.payment.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;

public record RefundRequest(
	    @NotNull @DecimalMin("0.01") BigDecimal amount,
	    @NotBlank String idempotencyKey
	) {}