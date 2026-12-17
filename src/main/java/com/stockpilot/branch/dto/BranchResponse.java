package com.stockpilot.branch.dto;

import java.util.UUID;

public record BranchResponse(
    UUID id,
    String name,
    String code,
    String address,
    String phone,
    String status
) {}