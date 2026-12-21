package com.stockpilot.customer.dto;

import com.stockpilot.customer.entity.Customer;

import java.time.Instant;
import java.util.UUID;

public record CustomerResponse(

        UUID id,

        String name,

        String phone,

        String email,

        String address,

        boolean portalEnabled,

        String status,

        Instant createdAt,

        Instant updatedAt

) {

    public static CustomerResponse from(Customer customer) {

        return new CustomerResponse(

                customer.getId(),

                customer.getName(),

                customer.getPhone(),

                customer.getEmail(),

                customer.getAddress(),

                customer.isPortalEnabled(),

                customer.getStatus(),

                customer.getCreatedAt(),

                customer.getUpdatedAt()
        );
    }
}