package com.stockpilot.supplierportal.repository;
import com.stockpilot.supplierportal.entity.SupplierPortalUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface SupplierPortalUserRepository extends JpaRepository<SupplierPortalUser, UUID> {
    Optional<SupplierPortalUser> findByEmail(String email);
    List<SupplierPortalUser> findByBusinessIdAndSupplierId(UUID businessId, UUID supplierId);
}