package com.stockpilot.business.repository;
import com.stockpilot.business.entity.BusinessMember;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface BusinessMemberRepository extends JpaRepository<BusinessMember, UUID> {
    Optional<BusinessMember> findByBusinessIdAndUserId(UUID businessId, UUID userId);
    List<BusinessMember> findByUserIdAndStatus(UUID userId, String status);
    List<BusinessMember> findByBusinessId(UUID businessId);
}