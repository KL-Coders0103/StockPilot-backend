package com.stockpilot.customer.dto;

import java.time.Instant;
import java.util.UUID;

public record CustomerResponse(

        UUID id,
        String name,
        String phone,
        String email,
        String address,
        String status,
        Instant createdAt,
        Instant updatedAt

) {}