package com.stockpilot.analytics.dto;

import java.math.BigDecimal;

public record InventoryAnalyticsResponse(
	    BigDecimal totalInventoryValue, long totalProducts,
	    long lowStockCount, long outOfStockCount
	) {}
