package com.stockpilot.purchase.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PurchaseReturnItemResponse(
	    UUID id, UUID productId, UUID batchId, BigDecimal quantity, BigDecimal unitCost
	) {}