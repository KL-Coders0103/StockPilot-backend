package com.stockpilot.customerportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerLoginRequest(
    @Email @NotBlank String email,
    @NotBlank String password
) {}