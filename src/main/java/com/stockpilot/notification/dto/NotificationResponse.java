package com.stockpilot.notification.dto;

import com.stockpilot.notification.entity.Notification;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(

        UUID id,

        UUID branchId,

        UUID sourceId,

        String type,

        String title,

        String message,

        boolean read,

        boolean active,

        Instant createdAt,

        Instant readAt

) {

    public static NotificationResponse from(
            Notification notification) {

        return new NotificationResponse(

                notification.getId(),

                notification.getBranchId(),

                notification.getSourceId(),

                notification.getType(),

                notification.getTitle(),

                notification.getMessage(),

                notification.isRead(),

                notification.isActive(),

                notification.getCreatedAt(),

                notification.getReadAt()
        );
    }
}