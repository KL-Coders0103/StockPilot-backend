package com.stockpilot.customerportal.repository;
import com.stockpilot.customerportal.entity.CustomerPortalUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface CustomerPortalUserRepository extends JpaRepository<CustomerPortalUser, UUID> {
    Optional<CustomerPortalUser> findByEmail(String email);
}