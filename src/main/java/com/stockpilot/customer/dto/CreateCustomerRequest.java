package com.stockpilot.customer.dto;

import jakarta.validation.constraints.*;

public record CreateCustomerRequest(

        @NotBlank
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