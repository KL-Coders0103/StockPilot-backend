package com.stockpilot.employee.dto;

import java.util.List;
import java.util.UUID;

public record UpdateEmployeeRequest(
    String name,
    String phone,
    List<UUID> branchIds
) {}