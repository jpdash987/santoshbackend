package com.doctorportal.config;

import com.doctorportal.service.TenantService;
import com.doctorportal.tenant.Tenant;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

public class TenantFilter extends OncePerRequestFilter {

    private final TenantService tenantService;
    private final String adminHost;

    // Controlled by properties (enable in dev)
    private final boolean allowHeaderOverride;         // e.g., tenant.allowHeaderOverride=true
    private final boolean headerOverrideOnlyForIpHost; // e.g., tenant.headerOverride.onlyForIpHosts=true

    public TenantFilter(TenantService tenantService,
                        String adminHost,
                        boolean allowHeaderOverride,
                        boolean headerOverrideOnlyForIpHost) {
        this.tenantService = tenantService;
        this.adminHost = adminHost;
        this.allowHeaderOverride = allowHeaderOverride;
        this.headerOverrideOnlyForIpHost = headerOverrideOnlyForIpHost;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();
        String host = request.getHeader("Host");



        try {
            // 0) Public resolver: NEVER needs a tenant
            if (path.startsWith("/api/public/resolve-tenant")) {
                filterChain.doFilter(request, response);
                return;
            }

            // 🔥 NEW: auth endpoints must NOT be host-tenant resolved
            if (path.startsWith("/api/auth/")) {
                filterChain.doFilter(request, response);
                return;
            }

            // 1) DEV: trust X-Tenant-Id header (so mobile app via IP works)
            String headerTenant = request.getHeader("X-Tenant-Id");
            if (allowHeaderOverride && headerTenant != null && !headerTenant.isBlank()) {
                if (!headerOverrideOnlyForIpHost || isIpHost(host)) {
                    try {
                        UUID tid = UUID.fromString(headerTenant.trim());
                        TenantContext.setTenantId(tid);
                        filterChain.doFilter(request, response);
                        return;
                    } catch (IllegalArgumentException ignored) {
                        // fall through
                    }
                }
            }

            // 2) Admin host: no tenant
            if (host != null && adminHost != null && host.equalsIgnoreCase(adminHost)) {
                filterChain.doFilter(request, response);
                return;
            }

            // 3) Resolve tenant by Host for everything else (including /api/public/** like /public/clinics)
            if (host != null) {
                Tenant tenant = tenantService.findByHost(host).orElse(null);
                if (tenant == null || !tenant.isActive()) {
                    response.setStatus(HttpStatus.NOT_FOUND.value());
                    response.getWriter().write("Doctor not available");
                    return;
                }
                TenantContext.setTenantId(tenant.getId());
            } else {
                // No Host and no header tenant → fail fast
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                response.getWriter().write("Tenant not resolved");
                return;
            }

            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private static boolean isIpHost(String host) {
        if (host == null) return false;
        int idx = host.indexOf(':');
        if (idx > -1) host = host.substring(0, idx);
        String[] parts = host.split("\\.");
        if (parts.length != 4) return false;
        for (String p : parts) {
            try {
                int v = Integer.parseInt(p);
                if (v < 0 || v > 255) return false;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }
}