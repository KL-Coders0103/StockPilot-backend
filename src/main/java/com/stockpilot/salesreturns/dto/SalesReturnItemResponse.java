package com.stockpilot.salesreturns.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record SalesReturnItemResponse(
	    UUID id, UUID saleItemId, UUID productId, UUID batchId,
	    BigDecimal quantity, BigDecimal unitPrice, String disposition
	) {}
