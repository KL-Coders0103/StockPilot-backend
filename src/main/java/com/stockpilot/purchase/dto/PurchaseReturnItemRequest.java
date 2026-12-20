package com.stockpilot.purchase.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.*;

public record PurchaseReturnItemRequest(
	    @NotNull UUID productId,
	    UUID batchId,
	    @NotNull @DecimalMin("0.001") BigDecimal quantity,
	    @NotNull @DecimalMin("0") BigDecimal unitCost
	) {}