package com.stockpilot.purchase.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.*;

public record PurchaseReturnRequest(
	    @NotNull UUID branchId,
	    @NotNull UUID purchaseOrderId,
	    String reason,
	    @NotEmpty List<PurchaseReturnItemRequest> items
	) {}
