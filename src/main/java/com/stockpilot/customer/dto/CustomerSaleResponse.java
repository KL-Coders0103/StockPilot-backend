package com.stockpilot.customer.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CustomerSaleResponse(

        UUID saleId,

        UUID branchId,

        String invoiceNumber,

        BigDecimal subtotal,

        BigDecimal discount,

        BigDecimal tax,

        BigDecimal total,

        String status,

        OffsetDateTime createdAt

) {}