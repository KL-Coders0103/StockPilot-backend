package com.stockpilot.category.dto;

import java.util.UUID;

public record CategoryResponse(
    UUID id,
    String name,
    String description,
    String status
) {}