package com.stockpilot.supplierportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SupplierLoginRequest(
    @Email @NotBlank String email,
    @NotBlank String password
) {}