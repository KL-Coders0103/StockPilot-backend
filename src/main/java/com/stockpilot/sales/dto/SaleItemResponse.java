package com.stockpilot.sales.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record SaleItemResponse(
	    UUID id, UUID productId, BigDecimal quantity,
	    BigDecimal unitPrice, BigDecimal lineTotal
	) {}
