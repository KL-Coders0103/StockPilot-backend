package com.stockpilot.supplierportal.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record SupplierPurchaseOrderResponse(
	    UUID id, String orderNumber, String status,
	    LocalDate orderDate, LocalDate expectedDelivery,
	    String notes, List<SupplierPoItemResponse> items
	) {}
