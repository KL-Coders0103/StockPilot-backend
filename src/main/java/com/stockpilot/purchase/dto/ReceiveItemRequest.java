package com.stockpilot.purchase.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.*;

public record ReceiveItemRequest(
	    @NotNull UUID purchaseOrderItemId,
	    @NotNull @DecimalMin("0.001") BigDecimal receivedQuantity,
	    @NotNull @DecimalMin("0") BigDecimal unitCost,
	    @NotNull UUID batchId        
) {}
