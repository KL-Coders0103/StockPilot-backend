package com.stockpilot.product.controller;

import com.stockpilot.common.response.ApiResponse;
import com.stockpilot.product.dto.CreateProductRequest;
import com.stockpilot.product.dto.ProductResponse;
import com.stockpilot.product.dto.UpdateProductRequest;
import com.stockpilot.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','INVENTORY_STAFF','CASHIER')")
    public ApiResponse<Page<ProductResponse>> list(
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok(service.list(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','INVENTORY_STAFF','CASHIER')")
    public ApiResponse<ProductResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<ProductResponse> create(@Valid @RequestBody CreateProductRequest req) {
        return ApiResponse.ok("Product created", service.create(req));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<ProductResponse> update(@PathVariable UUID id,
                                               @RequestBody UpdateProductRequest req) {
        return ApiResponse.ok("Product updated", service.update(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ApiResponse<Void> archive(@PathVariable UUID id) {
        service.archive(id);
        return ApiResponse.ok("Product archived", null);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','INVENTORY_STAFF','CASHIER')")
    public ApiResponse<Page<ProductResponse>> search(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok(service.search(q, pageable));
    }

    @GetMapping("/barcode/{code}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','INVENTORY_STAFF','CASHIER')")
    public ApiResponse<ProductResponse> findByBarcode(@PathVariable String code) {
        return ApiResponse.ok(service.findByBarcode(code));
    }
}