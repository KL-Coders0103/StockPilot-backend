package com.stockpilot.unit.dto;

import jakarta.validation.constraints.NotBlank;

public record UnitRequest(
    @NotBlank String name,
    @NotBlank String abbreviation
) {}