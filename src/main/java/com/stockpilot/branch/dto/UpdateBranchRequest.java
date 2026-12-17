package com.stockpilot.branch.dto;

public record UpdateBranchRequest(
    String name,
    String code,
    String address,
    String phone
) {}