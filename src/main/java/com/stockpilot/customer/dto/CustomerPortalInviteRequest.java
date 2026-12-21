package com.stockpilot.customer.dto;

import jakarta.validation.constraints.*;

public record CustomerPortalInviteRequest(

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(min = 12, max = 72)
        String password

) {}