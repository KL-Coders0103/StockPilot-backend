package com.stockpilot.purchase.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.*;

public record SupplierInvoiceRequest(
	    @NotBlank String invoiceNumber,
	    LocalDate invoiceDate,
	    @NotNull @DecimalMin("0") BigDecimal amount,
	    String documentRef
) {}

