package com.stockpilot.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterOwnerRequest(
    @NotBlank String name,
    @Email @NotBlank String email,
    @Size(min = 8) String password,
    @NotBlank String businessName,
    @NotBlank String businessType
) {}