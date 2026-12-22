package com.stockpilot.customer.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CustomerSaleResponse(

        UUID id,
        UUID branchId,
        String invoiceNumber,
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal tax,
        BigDecimal total,
        String status,
        Instant createdAt

) {}