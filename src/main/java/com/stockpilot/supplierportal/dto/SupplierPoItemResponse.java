package com.stockpilot.supplierportal.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record SupplierPoItemResponse(
	    UUID id, UUID productId, String productName,
	    BigDecimal orderedQuantity, BigDecimal receivedQuantity,
	    BigDecimal unitPrice
	) {}
