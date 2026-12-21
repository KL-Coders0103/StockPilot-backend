package com.stockpilot.notification.service;

import com.stockpilot.batch.entity.Batch;
import com.stockpilot.batch.repository.BatchRepository;

import com.stockpilot.inventory.entity.Inventory;
import com.stockpilot.inventory.repository.InventoryRepository;
import com.stockpilot.inventory.service.InventoryAccess;

import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;

import com.stockpilot.notification.dto.*;
import com.stockpilot.notification.entity.*;
import com.stockpilot.notification.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;

    private final NotificationPreferenceRepository
            preferenceRepository;

    private final InventoryRepository inventoryRepository;

    private final BatchRepository batchRepository;

    private final InventoryAccess access;

    private final JdbcTemplate jdbcTemplate;

    // GET TENANT CONTEXT

    private TenantContext context() {

        var authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null

                || !authentication.isAuthenticated()

                || !(authentication.getDetails()
                        instanceof TenantContext ctx)

                || ctx.getBusinessId() == null

                || ctx.getUserId() == null) {

            throw new AccessDeniedException(
                    "Business authentication required");
        }

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)

                FROM business_members m

                JOIN users u ON u.id = m.user_id

                WHERE m.business_id = ?

                AND m.user_id = ?

                AND m.status = 'ACTIVE'

                AND u.status = 'ACTIVE'

                AND m.role IN (
                    'OWNER',
                    'MANAGER',
                    'INVENTORY_STAFF'
                )
                """,

                Integer.class,

                ctx.getBusinessId(),

                ctx.getUserId()
        );

        if (count == null || count == 0) {

            throw new AccessDeniedException(
                    "Notification access denied");
        }

        return ctx;
    }

    // DEFAULT NOTIFICATION PREFERENCES

    private NotificationPreference defaultPreferences(
            TenantContext context) {

        return NotificationPreference.builder()

                .id(UUID.randomUUID())

                .businessId(context.getBusinessId())

                .userId(context.getUserId())

                .lowStockEnabled(true)

                .expiryEnabled(true)

                .lowStockThreshold(BigDecimal.TEN)

                .expiryDays(30)

                .updatedAt(Instant.now())

                .build();
    }

    private NotificationPreference findPreferences(
            TenantContext context) {

        return preferenceRepository

                .findByBusinessIdAndUserId(

                        context.getBusinessId(),

                        context.getUserId()
                )

                .orElseGet(() ->
                        defaultPreferences(context));
    }

    // GET NOTIFICATION PREFERENCES

    @Transactional(readOnly = true)
    public PreferencesResponse getPreferences() {

        return PreferencesResponse.from(
                findPreferences(context())
        );
    }

    // UPDATE NOTIFICATION PREFERENCES

    @Transactional
    public PreferencesResponse updatePreferences(
            PreferencesRequest request) {

        TenantContext context = context();

        // Serialize preference updates for this member.

        var members = jdbcTemplate.queryForList("""
                SELECT id
                FROM business_members
                WHERE business_id = ?
                AND user_id = ?
                AND status = 'ACTIVE'
                FOR UPDATE
                """,

                context.getBusinessId(),

                context.getUserId()
        );

        if (members.isEmpty()) {

            throw new AccessDeniedException(
                    "Membership not found");
        }

        NotificationPreference preference =
                findPreferences(context);

        if (request.lowStockEnabled() != null) {

            preference.setLowStockEnabled(
                    request.lowStockEnabled());
        }

        if (request.expiryEnabled() != null) {

            preference.setExpiryEnabled(
                    request.expiryEnabled());
        }

        if (request.lowStockThreshold() != null) {

            preference.setLowStockThreshold(
                    request.lowStockThreshold());
        }

        if (request.expiryDays() != null) {

            preference.setExpiryDays(
                    request.expiryDays());
        }

        preference.setUpdatedAt(Instant.now());

        return PreferencesResponse.from(
                preferenceRepository.save(preference)
        );
    }

    // LIST NOTIFICATIONS

    @Transactional(readOnly = true)
    public Page<NotificationResponse> list(

            UUID branchId,

            int page,

            int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw AppException.badRequest(
                    "Invalid pagination");
        }

        TenantContext context = access.require(
                branchId, false, false);

        return repository

                .findByBusinessIdAndUserIdAndBranchIdAndActiveTrueOrderByCreatedAtDesc(

                        context.getBusinessId(),

                        context.getUserId(),

                        branchId,

                        PageRequest.of(page, size)
                )

                .map(NotificationResponse::from);
    }

    // FIND NOTIFICATION

    private Notification findNotification(

            UUID id,

            UUID branchId,

            TenantContext context) {

        return repository

                .findByIdAndBusinessIdAndUserIdAndBranchId(

                        id,

                        context.getBusinessId(),

                        context.getUserId(),

                        branchId
                )

                .orElseThrow(() ->

                        AppException.notFound(
                                "Notification not found")
                );
    }

    // GET NOTIFICATION DETAILS

    @Transactional(readOnly = true)
    public NotificationResponse get(

            UUID id,

            UUID branchId) {

        TenantContext context = access.require(
                branchId, false, false);

        return NotificationResponse.from(
                findNotification(id, branchId, context)
        );
    }

    // MARK NOTIFICATION AS READ

    @Transactional
    public NotificationResponse markRead(

            UUID id,

            UUID branchId) {

        TenantContext context = access.require(
                branchId, true, false);

        Notification notification =
                findNotification(id, branchId, context);

        if (!notification.isRead()) {

            notification.setRead(true);

            notification.setReadAt(Instant.now());
        }

        return NotificationResponse.from(
                repository.save(notification)
        );
    }

    // INTERNAL ALERT DATA

    private record Alert(

            UUID sourceId,

            String type,

            String title,

            String message

    ) {}

    private String key(String type, UUID sourceId) {

        return type + ":" + sourceId;
    }

    // REFRESH STOCK AND EXPIRY ALERTS

    @Transactional
    public List<NotificationResponse> refresh(
            UUID branchId) {

        TenantContext context = access.require(
                branchId, true, false);

        UUID businessId = context.getBusinessId();

        NotificationPreference preference =
                findPreferences(context);

        Map<String, Alert> alerts = new HashMap<>();

        // LOW-STOCK NOTIFICATIONS

        if (preference.isLowStockEnabled()) {

            List<Inventory> inventory =
                    inventoryRepository
                    .findByBusinessIdAndBranchId(

                            businessId,

                            branchId
                    );

            for (Inventory item : inventory) {

                if (item.getSellableQuantity().compareTo(

                        preference.getLowStockThreshold()) <= 0) {

                    Alert alert = new Alert(

                            item.getProductId(),

                            "LOW_STOCK",

                            "Low stock alert",

                            "Product " + item.getProductId()
                            + " has only "
                            + item.getSellableQuantity()
                                  .toPlainString()
                            + " sellable units remaining."
                    );

                    alerts.put(
                            key(alert.type(), alert.sourceId()),
                            alert
                    );
                }
            }
        }

        // EXPIRY NOTIFICATIONS

        if (preference.isExpiryEnabled()) {

            LocalDate today =
                    LocalDate.now(ZoneOffset.UTC);

            LocalDate limit =
                    today.plusDays(
                            preference.getExpiryDays());

            List<Batch> batches = batchRepository

                    .findByBusinessIdAndBranchId(

                            businessId,

                            branchId
                    );

            for (Batch batch : batches) {

                if (batch.getExpiryDate() == null
                        || batch.getQuantity().signum() <= 0) {

                    continue;
                }

                Alert alert;

                if (batch.getExpiryDate().isBefore(today)) {

                    alert = new Alert(

                            batch.getId(),

                            "EXPIRED_BATCH",

                            "Batch expired",

                            "Batch " + batch.getBatchNumber()
                            + " expired on "
                            + batch.getExpiryDate()
                    );

                } else if (
                        !batch.getExpiryDate().isAfter(limit)) {

                    alert = new Alert(

                            batch.getId(),

                            "EXPIRING_BATCH",

                            "Batch expiring soon",

                            "Batch " + batch.getBatchNumber()
                            + " expires on "
                            + batch.getExpiryDate()
                    );

                } else {

                    continue;
                }

                alerts.put(
                        key(alert.type(), alert.sourceId()),
                        alert
                );
            }
        }

        // FIND EXISTING NOTIFICATIONS

        List<Notification> existing = repository

                .findByBusinessIdAndUserIdAndBranchId(

                        businessId,

                        context.getUserId(),

                        branchId
                );

        Map<String, Notification> existingMap =
                new HashMap<>();

        for (Notification notification : existing) {

            existingMap.put(

                    key(
                            notification.getType(),
                            notification.getSourceId()
                    ),

                    notification
            );

            // Resolve alerts that are no longer applicable.

            if (!alerts.containsKey(

                    key(
                            notification.getType(),
                            notification.getSourceId()
                    ))) {

                notification.setActive(false);
            }
        }

        List<Notification> updated =
                new ArrayList<>(existing);

        // CREATE OR UPDATE CURRENT ALERTS

        for (Alert alert : alerts.values()) {

            String key = key(
                    alert.type(), alert.sourceId());

            Notification notification =
                    existingMap.get(key);

            if (notification == null) {

                notification = Notification.builder()

                        .id(UUID.randomUUID())

                        .businessId(businessId)

                        .userId(context.getUserId())

                        .branchId(branchId)

                        .sourceId(alert.sourceId())

                        .type(alert.type())

                        .title(alert.title())

                        .message(alert.message())

                        .read(false)

                        .active(true)

                        .createdAt(Instant.now())

                        .build();

                updated.add(notification);

            } else {

                if (!notification.isActive()) {

                    notification.setRead(false);

                    notification.setReadAt(null);

                    notification.setCreatedAt(Instant.now());
                }

                notification.setActive(true);

                notification.setTitle(alert.title());

                notification.setMessage(alert.message());
            }
        }

        repository.saveAll(updated);

        return updated.stream()

                .filter(Notification::isActive)

                .sorted(Comparator.comparing(
                        Notification::getCreatedAt)
                        .reversed())

                .map(NotificationResponse::from)

                .toList();
    }
}