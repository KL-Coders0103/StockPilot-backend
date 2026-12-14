package com.stockpilot.common.security;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class PortalContext {
    private final UUID businessId;
    private final UUID portalUserId;
    private final UUID supplierId;
    private final UUID customerId;
    private final PrincipalType type;
}