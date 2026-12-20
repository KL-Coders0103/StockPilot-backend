package com.stockpilot.salesreturns.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record SalesReturnResponse(
	    UUID id, UUID branchId, UUID saleId,
	    String returnNumber, LocalDate returnDate, String status,
	    String reason, List<SalesReturnItemResponse> items
	) {}
