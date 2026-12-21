package com.stockpilot.stockcount.dto;

import jakarta.validation.constraints.*;

import java.util.List;
import java.util.UUID;

public record CreateCountRequest(

        @NotNull
        UUID branchId,

        @NotEmpty
        @Size(max = 500)
        List<@NotNull UUID> batchIds,

        @Size(max = 500)
        String notes

) {}