package com.stockpilot.purchase.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PurchaseOrderItemResponse(
	    UUID id, UUID productId, BigDecimal orderedQuantity,
	    BigDecimal receivedQuantity, BigDecimal unitPrice
) {}