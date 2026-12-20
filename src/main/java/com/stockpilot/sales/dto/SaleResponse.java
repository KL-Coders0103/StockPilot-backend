package com.stockpilot.sales.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record SaleResponse(
	    UUID id, UUID branchId, String invoiceNumber,
	    UUID customerId, String customerName, String customerPhone,
	    BigDecimal subtotal, BigDecimal discount, BigDecimal tax, BigDecimal total,
	    String status, List<SaleItemResponse> items, List<PaymentResponse> payments
	) {}
