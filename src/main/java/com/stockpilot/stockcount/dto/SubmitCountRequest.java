package com.stockpilot.stockcount.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record SubmitCountRequest(

        @NotEmpty
        @Size(max = 500)
        List<@NotNull @Valid CountItemRequest> items

) {

    public record CountItemRequest(

            @NotNull
            UUID itemId,

            @NotNull
            @DecimalMin("0")
            @Digits(integer = 16, fraction = 3)
            BigDecimal countedQuantity,

            @DecimalMin("0")
            @Digits(integer = 13, fraction = 6)
            BigDecimal adjustmentCost

    ) {}
}