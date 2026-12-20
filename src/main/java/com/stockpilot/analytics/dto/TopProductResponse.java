package com.stockpilot.analytics.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TopProductResponse(
	    UUID productId, String productName, BigDecimal quantitySold, BigDecimal revenue
	) {}
