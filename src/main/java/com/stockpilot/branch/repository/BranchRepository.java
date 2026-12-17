package com.stockpilot.branch.repository;

import com.stockpilot.branch.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BranchRepository extends JpaRepository<Branch, UUID> {
    List<Branch> findByBusinessId(UUID businessId);
    Optional<Branch> findByIdAndBusinessId(UUID id, UUID businessId);
}