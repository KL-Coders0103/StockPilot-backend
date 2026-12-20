package com.stockpilot.purchase.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.*;

public record PurchaseOrderItemRequest(
	    @NotNull UUID productId,
	    @NotNull @DecimalMin("0.001") BigDecimal orderedQuantity,
	    @NotNull @DecimalMin("0") BigDecimal unitPrice
	) {}
