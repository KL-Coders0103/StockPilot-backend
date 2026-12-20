package com.stockpilot.supplier.dto;

import jakarta.validation.constraints.Email;

public record UpdateSupplierRequest(
    String name,
    String contactPerson,
    String phone,
    @Email String email,
    String address
) {}