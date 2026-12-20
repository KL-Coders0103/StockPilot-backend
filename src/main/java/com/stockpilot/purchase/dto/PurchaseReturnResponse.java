package com.stockpilot.purchase.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PurchaseReturnResponse(
	    UUID id, UUID branchId, UUID supplierId, UUID purchaseOrderId,
	    String returnNumber, LocalDate returnDate, String status,
	    String reason, List<PurchaseReturnItemResponse> items
	) {}
