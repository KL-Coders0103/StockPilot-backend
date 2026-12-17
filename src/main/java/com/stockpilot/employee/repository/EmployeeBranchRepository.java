package com.stockpilot.employee.repository;

import com.stockpilot.employee.entity.EmployeeBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface EmployeeBranchRepository extends JpaRepository<EmployeeBranch, UUID> {
    List<EmployeeBranch> findByBusinessIdAndMemberId(UUID businessId, UUID memberId);
    void deleteByBusinessIdAndMemberId(UUID businessId, UUID memberId);
}