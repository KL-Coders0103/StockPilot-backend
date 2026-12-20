package com.stockpilot.sales.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.*;

public record CreateSaleRequest(
	    @NotNull UUID branchId,
	    UUID customerId,                        
	    String customerName,                    
	    String customerPhone,                   
	    @DecimalMin("0") BigDecimal discount,
	    @NotEmpty List<SaleItemRequest> items,
	    @NotEmpty List<PaymentRequest> payments
	) {}
