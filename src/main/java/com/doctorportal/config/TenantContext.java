package com.doctorportal.config;

import java.util.UUID;

/**
 * Per-request tenant context using ThreadLocal.
 * - Set in TenantFilter at the beginning of a request
 * - Cleared in TenantFilter finally block
 */
public final class TenantContext {
    private static final ThreadLocal<UUID> TENANT_ID = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenantId(UUID tenantId) {
        TENANT_ID.set(tenantId);
    }

    public static UUID getTenantId() {
        return TENANT_ID.get();
    }

    public static String getTenantIdAsString() {
        UUID id = TENANT_ID.get();
        return id != null ? id.toString() : null;
    }

    public static boolean isSet() {
        return TENANT_ID.get() != null;
    }

    public static void clear() {
        TENANT_ID.remove();
    }
}