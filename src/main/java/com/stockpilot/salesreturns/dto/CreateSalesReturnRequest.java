package com.stockpilot.salesreturns.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.*;

public record CreateSalesReturnRequest(
	    @NotNull UUID branchId,
	    @NotNull UUID saleId,
	    String reason,
	    @NotEmpty List<SalesReturnItemRequest> items
	) {}
