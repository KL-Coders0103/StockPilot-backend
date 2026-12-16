package com.stockpilot.product.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(
    UUID id,
    String name,
    String sku,
    String barcode,
    UUID categoryId,
    UUID unitId,
    BigDecimal purchasePrice,
    BigDecimal sellingPrice,
    String currencyCode,
    BigDecimal reorderLevel,
    String hsnCode,
    String status
) {}