package com.stockpilot.common.security;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TenantContext {
	private final UUID businessId;
	private final UUID userId;
	private final Role role;
}
