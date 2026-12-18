package com.stockpilot.inventory.service;

import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class InventoryAccess {

    @PersistenceContext
    private EntityManager entityManager;

    public TenantContext require(
            UUID branchId,
            boolean write,
            boolean managerOnly) {

        var auth = SecurityContextHolder
                .getContext().getAuthentication();

        if (auth == null
                || !auth.isAuthenticated()
                || !(auth.getDetails() instanceof TenantContext ctx)
                || ctx.getBusinessId() == null
                || ctx.getUserId() == null) {

            throw new AccessDeniedException(
                    "Business authentication required");
        }

        boolean allowed = !entityManager.createNativeQuery("""
                SELECT 1
                FROM business_members m
                JOIN users u ON u.id = m.user_id
                WHERE m.business_id = :businessId
                AND m.user_id = :userId
                AND m.status = 'ACTIVE'
                AND u.status = 'ACTIVE'
                AND (
                    :managerOnly = false
                    OR m.role IN ('OWNER', 'MANAGER')
                )
                AND (
                    m.role = 'OWNER'
                    OR (
                        m.role IN ('MANAGER', 'INVENTORY_STAFF')
                        AND EXISTS (
                            SELECT 1 FROM employee_branches eb
                            WHERE eb.business_id = m.business_id
                            AND eb.member_id = m.id
                            AND eb.branch_id = :branchId
                        )
                    )
                )
                """)
                .setParameter("businessId", ctx.getBusinessId())
                .setParameter("userId", ctx.getUserId())
                .setParameter("branchId", branchId)
                .setParameter("managerOnly", managerOnly)
                .getResultList()
                .isEmpty();

        if (!allowed) {
            throw new AccessDeniedException(
                    "Branch access denied");
        }

        String sql = """
                SELECT id
                FROM branches
                WHERE id = :branchId
                AND business_id = :businessId
                AND status = 'ACTIVE'
                """;

        if (write) {
            sql += " FOR UPDATE";
        }

        boolean branchExists = !entityManager
                .createNativeQuery(sql)
                .setParameter("branchId", branchId)
                .setParameter("businessId", ctx.getBusinessId())
                .getResultList()
                .isEmpty();

        if (!branchExists) {
            throw AppException.notFound(
                    "Active branch not found");
        }

        return ctx;
    }

    public void validateProduct(
            UUID businessId, UUID productId) {

        boolean exists = !entityManager.createNativeQuery("""
                SELECT id FROM products
                WHERE id = :productId
                AND business_id = :businessId
                """)
                .setParameter("productId", productId)
                .setParameter("businessId", businessId)
                .getResultList()
                .isEmpty();

        if (!exists) {
            throw AppException.notFound("Product not found");
        }
    }

    public void claimRequest(
            UUID businessId,
            UUID branchId,
            UUID requestId) {

        int inserted = entityManager.createNativeQuery("""
                INSERT INTO inventory_commands
                    (business_id, branch_id, request_id)
                VALUES
                    (:businessId, :branchId, :requestId)
                ON CONFLICT DO NOTHING
                """)
                .setParameter("businessId", businessId)
                .setParameter("branchId", branchId)
                .setParameter("requestId", requestId)
                .executeUpdate();

        if (inserted == 0) {
            throw AppException.conflict(
                    "This stock request has already been processed");
        }
    }
}