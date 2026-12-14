package com.stockpilot.business.repository;
import com.stockpilot.business.entity.Business;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface BusinessRepository extends JpaRepository<Business, UUID> {}