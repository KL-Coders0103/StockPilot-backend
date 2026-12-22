package com.stockpilot.notification.repository;

import com.stockpilot.notification.entity.Notification;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository
        extends JpaRepository<Notification, UUID> {

    List<Notification>
        findByBusinessIdAndUserIdAndBranchId(

                UUID businessId,

                UUID userId,

                UUID branchId
        );

    Page<Notification>
        findByBusinessIdAndUserIdAndBranchIdAndActiveTrueOrderByCreatedAtDesc(

                UUID businessId,

                UUID userId,

                UUID branchId,

                Pageable pageable
        );

    Optional<Notification>
        findByIdAndBusinessIdAndUserIdAndBranchId(

                UUID id,

                UUID businessId,

                UUID userId,

                UUID branchId
        );
}