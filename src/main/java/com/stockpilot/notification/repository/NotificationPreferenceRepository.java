package com.stockpilot.notification.repository;

import com.stockpilot.notification.entity.NotificationPreference;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface NotificationPreferenceRepository
        extends JpaRepository<NotificationPreference, UUID> {

    Optional<NotificationPreference>
        findByBusinessIdAndUserId(

                UUID businessId,

                UUID userId
        );
}