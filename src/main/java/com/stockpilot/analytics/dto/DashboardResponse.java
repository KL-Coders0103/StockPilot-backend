package com.stockpilot.analytics.dto;

import java.math.BigDecimal;

public record DashboardResponse(
	    long totalSales, BigDecimal totalRevenue, BigDecimal totalProfit,
	    long lowStockCount, long outOfStockCount, long expiringSoonCount
	) {}
