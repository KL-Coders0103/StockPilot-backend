package com.stockpilot.category.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.category.dto.CategoryRequest;
import com.stockpilot.category.dto.CategoryResponse;
import com.stockpilot.category.entity.Category;
import com.stockpilot.category.repository.CategoryRepository;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository repo;

    private TenantContext ctx() {
        return (TenantContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
    }

    public List<CategoryResponse> list() {
        return repo.findByBusinessId(ctx().getBusinessId())
            .stream().map(this::toResponse).toList();
    }

    public CategoryResponse get(UUID id) {
        Category c = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Category not found"));
        return toResponse(c);
    }

    @Transactional
    @Auditable(entityType = "CATEGORY", action = "CREATE")
    public CategoryResponse create(CategoryRequest req) {
        UUID businessId = ctx().getBusinessId();
        if (repo.existsByBusinessIdAndName(businessId, req.name())) {
            throw AppException.conflict("Category name already exists");
        }
        Category c = Category.builder()
            .id(UUID.randomUUID())
            .businessId(businessId)
            .name(req.name())
            .description(req.description())
            .status("ACTIVE")
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
        repo.save(c);
        return toResponse(c);
    }

    @Transactional
    @Auditable(entityType = "CATEGORY", action = "UPDATE")
    public CategoryResponse update(UUID id, CategoryRequest req) {
        Category c = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Category not found"));
        if (req.name() != null) c.setName(req.name());
        if (req.description() != null) c.setDescription(req.description());
        c.setUpdatedAt(Instant.now());
        repo.save(c);
        return toResponse(c);
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription(), c.getStatus());
    }
}