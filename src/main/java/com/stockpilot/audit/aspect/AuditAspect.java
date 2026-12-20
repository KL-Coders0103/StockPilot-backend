package com.stockpilot.audit.aspect;

import com.stockpilot.audit.annotation.Auditable;
import com.stockpilot.audit.service.AuditService;
import com.stockpilot.common.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditService auditService;

    @AfterReturning(
        pointcut = "@annotation(auditable)",
        returning = "result"
    )
    public void logAudit(JoinPoint joinPoint, Auditable auditable, Object result) {
        TenantContext ctx = getCtx();
        if (ctx == null) return;

        UUID entityId = extractEntityId(result, joinPoint);
        String afterState = result != null ? result.toString() : null;

        auditService.record(
            ctx.getBusinessId(),
            ctx.getUserId(),
            auditable.entityType(),
            entityId,
            auditable.action(),
            null,           // beforeState — can be enhanced for updates
            afterState
        );
    }

    private TenantContext getCtx() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getDetails() instanceof TenantContext ctx)) {
            return null;
        }
        return ctx;
    }

    private UUID extractEntityId(Object result, JoinPoint joinPoint) {
        // Try to extract UUID from result (e.g., response record has id() method)
        if (result != null) {
            try {
                var method = result.getClass().getMethod("id");
                Object id = method.invoke(result);
                if (id instanceof UUID uuid) return uuid;
            } catch (Exception ignored) {}
        }
        // Fallback: try first method argument if UUID
        for (Object arg : joinPoint.getArgs()) {
            if (arg instanceof UUID uuid) return uuid;
        }
        return null;
    }
}