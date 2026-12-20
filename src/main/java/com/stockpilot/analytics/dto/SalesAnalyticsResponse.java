package com.stockpilot.analytics.dto;

import java.math.BigDecimal;

public record SalesAnalyticsResponse(
	    long totalSales, BigDecimal totalRevenue, BigDecimal totalDiscount,
	    BigDecimal averageOrderValue
	) {}
