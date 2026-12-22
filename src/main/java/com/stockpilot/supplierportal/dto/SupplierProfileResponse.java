package com.stockpilot.supplierportal.dto;

import java.util.UUID;

public record SupplierProfileResponse(
	    UUID id, String name, String email, String status
	) {}
