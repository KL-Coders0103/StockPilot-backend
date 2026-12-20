package com.stockpilot.purchase.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.*;

public record ReceiveGoodsRequest(
	    @NotNull UUID branchId,
	    @NotNull LocalDate receivedDate,
	    String notes,
	    @NotEmpty List<ReceiveItemRequest> items
) {}
