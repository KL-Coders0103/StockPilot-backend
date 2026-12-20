package com.stockpilot.analytics.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record BranchAnalyticsResponse(
	    UUID branchId, String branchName, long totalSales, BigDecimal revenue
	) {}