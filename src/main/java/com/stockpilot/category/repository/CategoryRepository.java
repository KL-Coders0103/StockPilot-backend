package com.stockpilot.category.repository;

import com.stockpilot.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    List<Category> findByBusinessId(UUID businessId);
    Optional<Category> findByIdAndBusinessId(UUID id, UUID businessId);
    boolean existsByBusinessIdAndName(UUID businessId, String name);
}