package com.stockpilot.supplierportal.repository;

import com.stockpilot.supplierportal.entity.SupplierNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SupplierNotificationRepository extends JpaRepository<SupplierNotification, UUID> {

    Page<SupplierNotification> findByBusinessIdAndSupplierPortalUserIdOrderByCreatedAtDesc(
        UUID businessId, UUID supplierPortalUserId, Pageable pageable);

    Optional<SupplierNotification> findByIdAndBusinessIdAndSupplierPortalUserId(
        UUID id, UUID businessId, UUID supplierPortalUserId);

    long countByBusinessIdAndSupplierPortalUserIdAndReadFalse(
        UUID businessId, UUID supplierPortalUserId);
}