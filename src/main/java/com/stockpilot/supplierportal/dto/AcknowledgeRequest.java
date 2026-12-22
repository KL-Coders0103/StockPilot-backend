package com.stockpilot.supplierportal.dto;

import java.time.LocalDate;

public record AcknowledgeRequest(
	    LocalDate expectedDelivery,
	    String notes
	) {}
