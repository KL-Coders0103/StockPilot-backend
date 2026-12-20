package com.stockpilot.analytics.service;

import com.stockpilot.analytics.dto.*;
import com.stockpilot.analytics.repository.AnalyticsRepository;
import com.stockpilot.common.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final AnalyticsRepository repo;

    private TenantContext ctx() {
        return (TenantContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
    }

    // ===== Dashboard =====

    public DashboardResponse dashboard() {
        UUID businessId = ctx().getBusinessId();

        List<Object[]> salesData = repo.salesTotals(businessId);
        long totalSales = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        if (!salesData.isEmpty() && salesData.get(0) != null) {
            Object[] row = salesData.get(0);
            totalSales = ((Number) row[0]).longValue();
            totalRevenue = toBigDecimal(row[1]);
        }

        long lowStock = repo.lowStockCount(businessId);
        long expiringSoon = repo.expiringSoonCount(businessId);

        BigDecimal totalProfit = BigDecimal.ZERO;
        List<Object[]> profitData = repo.profitTotals(businessId);
        if (!profitData.isEmpty() && profitData.get(0) != null) {
            Object[] row = profitData.get(0);
            BigDecimal revenue = toBigDecimal(row[0]);
            BigDecimal cost = toBigDecimal(row[1]);
            totalProfit = revenue.subtract(cost);
        }

        return new DashboardResponse(
            totalSales, totalRevenue, totalProfit,
            lowStock, 0, expiringSoon
        );
    }

    // ===== Sales Analytics =====

    public SalesAnalyticsResponse salesAnalytics() {
        UUID businessId = ctx().getBusinessId();
        List<Object[]> data = repo.salesTotals(businessId);

        long totalSales = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;

        if (!data.isEmpty() && data.get(0) != null) {
            Object[] row = data.get(0);
            totalSales = ((Number) row[0]).longValue();
            totalRevenue = toBigDecimal(row[1]);
            totalDiscount = toBigDecimal(row[2]);
        }

        BigDecimal avg = totalSales == 0 ? BigDecimal.ZERO
            : totalRevenue.divide(BigDecimal.valueOf(totalSales), 2, RoundingMode.HALF_UP);

        return new SalesAnalyticsResponse(totalSales, totalRevenue, totalDiscount, avg);
    }

    // ===== Profit Analytics =====

    public ProfitAnalyticsResponse profitAnalytics() {
        UUID businessId = ctx().getBusinessId();
        List<Object[]> data = repo.profitTotals(businessId);

        BigDecimal revenue = BigDecimal.ZERO;
        BigDecimal cost = BigDecimal.ZERO;

        if (!data.isEmpty() && data.get(0) != null) {
            Object[] row = data.get(0);
            revenue = toBigDecimal(row[0]);
            cost = toBigDecimal(row[1]);
        }

        return new ProfitAnalyticsResponse(revenue, cost, revenue.subtract(cost));
    }

    // ===== Top Products =====

    public List<TopProductResponse> topProducts(int limit) {
        UUID businessId = ctx().getBusinessId();
        List<Object[]> data = repo.topProducts(businessId);

        return data.stream()
            .limit(limit)
            .map(row -> new TopProductResponse(
                (UUID) row[0],
                (String) row[1],
                toBigDecimal(row[2]),
                toBigDecimal(row[3])
            ))
            .toList();
    }

    // ===== Branch Analytics =====

    public List<BranchAnalyticsResponse> branchAnalytics() {
        UUID businessId = ctx().getBusinessId();
        List<Object[]> data = repo.branchAnalytics(businessId);

        return data.stream()
            .map(row -> new BranchAnalyticsResponse(
                (UUID) row[0],
                (String) row[1],
                ((Number) row[2]).longValue(),
                toBigDecimal(row[3])
            ))
            .toList();
    }

    // ===== Inventory Analytics =====

    public InventoryAnalyticsResponse inventoryAnalytics() {
        UUID businessId = ctx().getBusinessId();
        List<Object[]> data = repo.inventoryAnalytics(businessId);

        BigDecimal totalValue = BigDecimal.ZERO;
        long totalProducts = 0;
        long outOfStock = 0;

        if (!data.isEmpty() && data.get(0) != null) {
            Object[] row = data.get(0);
            totalValue = toBigDecimal(row[0]);
            totalProducts = ((Number) row[1]).longValue();
            outOfStock = ((Number) row[2]).longValue();
        }

        long lowStock = repo.lowStockCount(businessId);

        return new InventoryAnalyticsResponse(totalValue, totalProducts, lowStock, outOfStock);
    }

    // ===== Helper =====

    private BigDecimal toBigDecimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        if (o instanceof BigDecimal bd) return bd;
        if (o instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
        return BigDecimal.ZERO;
    }
}