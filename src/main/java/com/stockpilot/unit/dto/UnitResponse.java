package com.stockpilot.unit.dto;

import java.util.UUID;

public record UnitResponse(
    UUID id,
    String name,
    String abbreviation,
    String status
) {}