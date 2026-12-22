package com.stockpilot.analytics.repository;

import com.stockpilot.sales.entity.Sale;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AnalyticsRepository
        extends Repository<Sale, UUID> {

    // ===== Sales Analytics =====

    @Query("""
        SELECT COUNT(s),
               COALESCE(SUM(s.total), 0),
               COALESCE(SUM(s.discount), 0)
        FROM Sale s
        WHERE s.businessId = :businessId
        """)
    List<Object[]> salesTotals(
            @Param("businessId") UUID businessId);


    @Query("""
        SELECT s.id,
               s.invoiceNumber,
               s.total,
               s.createdAt
        FROM Sale s
        WHERE s.businessId = :businessId
        ORDER BY s.createdAt DESC
        """)
    List<Object[]> recentSales(
            @Param("businessId") UUID businessId);


    // ===== Profit Analytics =====

    @Query("""
        SELECT COALESCE(SUM(si.lineTotal), 0),
               COALESCE(SUM(si.unitCost * si.quantity), 0)
        FROM SaleItem si
        JOIN Sale s ON si.saleId = s.id
        WHERE s.businessId = :businessId
        """)
    List<Object[]> profitTotals(
            @Param("businessId") UUID businessId);


    // ===== Top Products =====

    @Query("""
        SELECT si.productId,
               p.name,
               SUM(si.quantity),
               SUM(si.lineTotal)
        FROM SaleItem si
        JOIN Sale s ON si.saleId = s.id
        JOIN Product p ON si.productId = p.id
        WHERE s.businessId = :businessId
        GROUP BY si.productId, p.name
        ORDER BY SUM(si.quantity) DESC
        """)
    List<Object[]> topProducts(
            @Param("businessId") UUID businessId);


    // ===== Branch Analytics =====

    @Query("""
        SELECT s.branchId,
               b.name,
               COUNT(s),
               COALESCE(SUM(s.total), 0)
        FROM Sale s
        JOIN Branch b ON s.branchId = b.id
        WHERE s.businessId = :businessId
        GROUP BY s.branchId, b.name
        ORDER BY SUM(s.total) DESC
        """)
    List<Object[]> branchAnalytics(
            @Param("businessId") UUID businessId);


    // ===== Inventory Analytics =====

    @Query(value = """
        SELECT
            COALESCE(SUM(inventory_value), 0),
            COUNT(DISTINCT product_id),
            COUNT(CASE WHEN sellable_quantity <= 0
                       THEN 1 END)
        FROM inventory
        WHERE business_id = :businessId
        """, nativeQuery = true)
    List<Object[]> inventoryAnalytics(
            @Param("businessId") UUID businessId);


    // ===== Low Stock =====

    @Query(value = """
        SELECT COUNT(*)
        FROM inventory i
        JOIN products p ON i.product_id = p.id
        WHERE i.business_id = :businessId
          AND i.sellable_quantity <= p.reorder_level
        """, nativeQuery = true)
    long lowStockCount(
            @Param("businessId") UUID businessId);


    // ===== Expiring Soon Batches =====

    @Query(value = """
        SELECT COUNT(*)
        FROM batches
        WHERE business_id = :businessId
          AND expiry_date IS NOT NULL
          AND expiry_date BETWEEN CURRENT_DATE
              AND CURRENT_DATE + INTERVAL '30 days'
          AND quantity > 0
        """, nativeQuery = true)
    long expiringSoonCount(
            @Param("businessId") UUID businessId);
}