package com.stockpilot.customer.dto;

import jakarta.validation.constraints.*;

public record UpdateCustomerRequest(

        @Size(min = 1, max = 150)
        String name,

        @Size(max = 20)
        String phone,

        @Email
        @Size(max = 255)
        String email,

        @Size(max = 2000)
        String address,

        @Pattern(regexp = "ACTIVE|INACTIVE")
        String status

) {}