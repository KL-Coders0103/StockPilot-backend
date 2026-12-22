package com.stockpilot.notification.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PreferencesRequest(

        Boolean lowStockEnabled,

        Boolean expiryEnabled,

        @DecimalMin("0")
        @Digits(integer = 16, fraction = 3)
        BigDecimal lowStockThreshold,

        @Min(0)
        @Max(365)
        Integer expiryDays

) {}