package com.stockpilot.supplier.dto;

import com.stockpilot.supplier.entity.Supplier;

import java.util.UUID;

public record SupplierResponse(
    UUID id,
    String name,
    String contactPerson,
    String phone,
    String email,
    String address,
    Boolean portalEnabled,
    String status
) {
    public static SupplierResponse from(Supplier s) {
        return new SupplierResponse(
            s.getId(), s.getName(), s.getContactPerson(),
            s.getPhone(), s.getEmail(), s.getAddress(),
            s.getPortalEnabled(), s.getStatus()
        );
    }
}