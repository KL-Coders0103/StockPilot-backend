package com.stockpilot.sales.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.*;

public record SaleItemRequest(
	    @NotNull UUID productId,
	    @NotNull @DecimalMin("0.001") BigDecimal quantity,
	    @NotNull @DecimalMin("0") BigDecimal unitPrice,
	    BigDecimal unitCost
	) {}
