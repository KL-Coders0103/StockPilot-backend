package com.stockpilot.supplierportal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.*;

public record SupplierInvoiceUploadRequest(
	    @NotBlank String invoiceNumber,
	    LocalDate invoiceDate,
	    @NotNull @DecimalMin("0") BigDecimal amount
	) {}
