package com.stockpilot.employee.dto;

import java.util.List;
import java.util.UUID;

public record EmployeeResponse(
    UUID userId,
    UUID memberId,
    String name,
    String email,
    String phone,
    String role,
    String status,
    List<UUID> branchIds
) {}