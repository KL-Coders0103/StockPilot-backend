package com.stockpilot.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateProductRequest(
    @NotBlank String name,
    @NotBlank String sku,
    String barcode,
    UUID categoryId,
    UUID unitId,
    @NotNull BigDecimal purchasePrice,
    @NotNull BigDecimal sellingPrice,
    String currencyCode,
    BigDecimal reorderLevel,
    String hsnCode
) {}