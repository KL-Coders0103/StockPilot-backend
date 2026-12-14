package com.stockpilot.auth.dto;

import java.util.UUID;

public record AuthResponse(
    String accessToken,
    String refreshToken,
    UUID userId,
    UUID businessId,
    String role,
    String principalType
) {}