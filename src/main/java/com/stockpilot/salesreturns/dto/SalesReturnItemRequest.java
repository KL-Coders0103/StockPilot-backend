package com.stockpilot.salesreturns.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.*;

public record SalesReturnItemRequest(
	    @NotNull UUID saleItemId,
	    @NotNull @DecimalMin("0.001") BigDecimal quantity,
	    @NotBlank String disposition,  
	    UUID batchId
	) {}
