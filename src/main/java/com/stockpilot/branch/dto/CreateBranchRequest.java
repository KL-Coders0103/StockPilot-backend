package com.stockpilot.branch.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateBranchRequest(
    @NotBlank String name,
    String code,
    String address,
    String phone
) {}