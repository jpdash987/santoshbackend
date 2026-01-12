package com.doctorportal.service;

import com.doctorportal.repository.TenantRepository;
import com.doctorportal.tenant.Tenant;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;

    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    public Optional<Tenant> findByHost(String hostHeader) {
        if (hostHeader == null) return Optional.empty();

        // Strip port if present
        String host = hostHeader.split(":")[0];

        // 1. Exact domain match
        Optional<Tenant> byDomain = tenantRepository.findByDomainIgnoreCase(host);
        if (byDomain.isPresent()) {
            Tenant t = byDomain.get();
            System.out.println("DEBUG findByHost domain=" + host + " -> " + t.getId()
                    + " / " + t.getDomain());
            return byDomain;
        }

        // 2. Subdomain slug.yourapp.com
        String[] parts = host.split("\\.");
        if (parts.length >= 3) {
            String subdomain = parts[0];
            Optional<Tenant> bySlug = tenantRepository.findBySlugIgnoreCase(subdomain);
            bySlug.ifPresent(t ->
                    System.out.println("DEBUG findByHost slug=" + subdomain + " -> " + t.getId()
                            + " / " + t.getSlug()));
            return bySlug;
        }

        System.out.println("DEBUG findByHost no tenant for host=" + host);
        return Optional.empty();
    }

    public boolean isInactive(UUID tenantId) {
        return tenantRepository.findById(tenantId)
                .map(t -> !t.isActive())
                .orElse(true);
    }
    public Optional<Tenant> findById(UUID id) {
        return tenantRepository.findById(id);
    }


    public List<Tenant> findAll() {
        return tenantRepository.findAll();
    }
}