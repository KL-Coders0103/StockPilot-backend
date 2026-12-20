package com.stockpilot.product.service;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.common.exception.AppException;
import com.stockpilot.common.security.TenantContext;
import com.stockpilot.product.dto.CreateProductRequest;
import com.stockpilot.product.dto.ProductResponse;
import com.stockpilot.product.dto.UpdateProductRequest;
import com.stockpilot.product.entity.Product;
import com.stockpilot.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repo;

    private TenantContext ctx() {
        return (TenantContext) SecurityContextHolder.getContext()
            .getAuthentication().getDetails();
    }

    public Page<ProductResponse> list(Pageable pageable) {
        return repo.findByBusinessId(ctx().getBusinessId(), pageable)
            .map(this::toResponse);
    }

    public ProductResponse get(UUID id) {
        Product p = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Product not found"));
        return toResponse(p);
    }

    @Transactional
    @Auditable(entityType = "PRODUCT", action = "CREATE")
    public ProductResponse create(CreateProductRequest req) {
        UUID businessId = ctx().getBusinessId();

        if (repo.existsByBusinessIdAndSku(businessId, req.sku())) {
            throw AppException.conflict("SKU already exists");
        }
        if (req.barcode() != null && !req.barcode().isBlank()
                && repo.existsByBusinessIdAndBarcode(businessId, req.barcode())) {
            throw AppException.conflict("Barcode already exists");
        }

        Product p = Product.builder()
            .id(UUID.randomUUID())
            .businessId(businessId)
            .categoryId(req.categoryId())
            .unitId(req.unitId())
            .name(req.name())
            .sku(req.sku())
            .barcode(req.barcode())
            .purchasePrice(req.purchasePrice())
            .sellingPrice(req.sellingPrice())
            .reorderLevel(req.reorderLevel() != null ? req.reorderLevel() : java.math.BigDecimal.ZERO)
            .status("ACTIVE")
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
        repo.save(p);
        return toResponse(p);
    }

    @Transactional
    @Auditable(entityType = "PRODUCT", action = "UPDATE")
    public ProductResponse update(UUID id, UpdateProductRequest req) {
        Product p = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Product not found"));

        if (req.name() != null) p.setName(req.name());
        if (req.barcode() != null) p.setBarcode(req.barcode());
        if (req.categoryId() != null) p.setCategoryId(req.categoryId());
        if (req.unitId() != null) p.setUnitId(req.unitId());
        if (req.purchasePrice() != null) p.setPurchasePrice(req.purchasePrice());
        if (req.sellingPrice() != null) p.setSellingPrice(req.sellingPrice());
        if (req.reorderLevel() != null) p.setReorderLevel(req.reorderLevel());

        p.setUpdatedAt(Instant.now());
        repo.save(p);
        return toResponse(p);
    }

    @Transactional
    @Auditable(entityType = "PRODUCT", action = "ARCHIVE")
    public void archive(UUID id) {
        Product p = repo.findByIdAndBusinessId(id, ctx().getBusinessId())
            .orElseThrow(() -> AppException.notFound("Product not found"));
        p.setStatus("ARCHIVED");
        p.setUpdatedAt(Instant.now());
        repo.save(p);
    }

    public Page<ProductResponse> search(String q, Pageable pageable) {
        return repo.search(ctx().getBusinessId(), q, pageable)
            .map(this::toResponse);
    }

    public ProductResponse findByBarcode(String code) {
        Product p = repo.findByBusinessIdAndBarcode(ctx().getBusinessId(), code)
            .orElseThrow(() -> AppException.notFound("Product not found"));
        return toResponse(p);
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(
            p.getId(), p.getName(), p.getSku(), p.getBarcode(),
            p.getCategoryId(), p.getUnitId(),
            p.getPurchasePrice(), p.getSellingPrice(),
            p.getReorderLevel(), p.getStatus());
    }
}