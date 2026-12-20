package com.stockpilot.sales.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;

public record PaymentRequest(
	    @NotBlank String method,               
	    @NotNull @DecimalMin("0.01") BigDecimal amount,
	    String gatewayReference                
	) {}
