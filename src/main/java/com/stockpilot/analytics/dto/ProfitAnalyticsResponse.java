package com.stockpilot.analytics.dto;

import java.math.BigDecimal;

public record ProfitAnalyticsResponse(
	    BigDecimal totalRevenue, BigDecimal totalCost, BigDecimal grossProfit
	) {}
