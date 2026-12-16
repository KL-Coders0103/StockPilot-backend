package com.stockpilot.category.controller;

import com.stockpilot.category.dto.CategoryRequest;
import com.stockpilot.category.dto.CategoryResponse;
import com.stockpilot.category.service.CategoryService;
import com.stockpilot.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','INVENTORY_STAFF')")
    public ApiResponse<List<CategoryResponse>> list() {
        return ApiResponse.ok(service.list());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','INVENTORY_STAFF')")
    public ApiResponse<CategoryResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<CategoryResponse> create(@Valid @RequestBody CategoryRequest req) {
        return ApiResponse.ok("Category created", service.create(req));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<CategoryResponse> update(@PathVariable UUID id,
                                                @RequestBody CategoryRequest req) {
        return ApiResponse.ok("Category updated", service.update(id, req));
    }
}