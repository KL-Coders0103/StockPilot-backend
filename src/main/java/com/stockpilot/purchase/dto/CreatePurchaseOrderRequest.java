package com.stockpilot.purchase.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import jakarta.validation.constraints.*;

public record CreatePurchaseOrderRequest(
	    @NotNull UUID branchId,
	    @NotNull UUID supplierId,
	    LocalDate expectedDelivery,
	    String notes,
	    @NotEmpty List<PurchaseOrderItemRequest> items
	) {}
