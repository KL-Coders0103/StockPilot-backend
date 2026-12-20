package com.stockpilot.purchase.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PurchaseOrderResponse(
	    UUID id, UUID branchId, UUID supplierId, String orderNumber,
	    String status, LocalDate orderDate, LocalDate expectedDelivery,
	    String notes, List<PurchaseOrderItemResponse> items
) {}