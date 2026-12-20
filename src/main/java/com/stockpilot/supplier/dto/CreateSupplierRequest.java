package com.stockpilot.supplier.dto;

import jakarta.validation.constraints.*;

public record CreateSupplierRequest(
    @NotBlank String name,
    String contactPerson,
    String phone,
    @Email String email,
    String address
) {}