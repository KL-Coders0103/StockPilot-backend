package com.stockpilot.sales.dto;

import java.math.BigDecimal;

public record SalesSummaryResponse(
	    long totalSales, BigDecimal totalRevenue, BigDecimal totalDiscount
	) {}
