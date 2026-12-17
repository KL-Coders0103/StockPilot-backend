package com.stockpilot.employee.dto;

import com.stockpilot.common.security.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateEmployeeRequest(
    @NotBlank String name,
    @Email @NotBlank String email,
    @Size(min = 8) String password,
    @NotNull Role role,
    List<UUID> branchIds
) {}