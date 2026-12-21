package com.stockpilot.customer.dto;

import jakarta.validation.constraints.*;

public record CustomerRequest(

        @NotBlank(message = "Customer name is required")
        @Size(max = 150)
        String name,

        @Size(max = 20)
        String phone,

        @Email
        @Size(max = 255)
        String email,

        @Size(max = 2000)
        String address

) {}