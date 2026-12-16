package com.stockpilot.product.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateProductRequest(
    String name,
    String barcode,
    UUID categoryId,
    UUID unitId,
    BigDecimal purchasePrice,
    BigDecimal sellingPrice,
    BigDecimal reorderLevel,
    String hsnCode
) {}