package com.doctorportal.service;

import com.doctorportal.config.TenantContext;
import com.doctorportal.dto.PublicConfigDto;
import com.doctorportal.tenant.Tenant;
import com.doctorportal.repository.TenantRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PublicConfigService {

    private final TenantRepository tenantRepository;

    public PublicConfigService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    public PublicConfigDto loadConfigByHost(String host) {
        String normalizedHost = (host == null) ? "" : host.toLowerCase(Locale.ROOT);

        // Prefer domain-based resolution for public routes
        Optional<Tenant> byDomain = tenantRepository.findFirstByDomain(normalizedHost);

        Tenant tenant = byDomain.orElseGet(() -> {
            // Fallback to TenantContext if a Host-based filter already set it
            UUID tenantId = TenantContext.getTenantId();
            if (tenantId == null) {
                throw new IllegalStateException("Unknown tenant domain: " + host);
            }
            return tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new IllegalStateException("Tenant not found for id: " + tenantId));
        });

        List<String> languages = resolveLanguages(tenant);
        String defaultLang = resolveDefaultLanguage(tenant, languages);

        PublicConfigDto dto = new PublicConfigDto();
        dto.setTenantId(tenant.getId());
        dto.setDomain(normalizedHost);
        dto.setDefaultLanguage(defaultLang);
        dto.setLanguages(languages.isEmpty() ? List.of(defaultLang) : languages);
        return dto;
    }

    private List<String> resolveLanguages(Tenant tenant) {
        String csv = tenant.getLanguagesCsv();
        if (csv == null || csv.isBlank()) {
            return tenant.getDefaultLanguage() != null ? List.of(tenant.getDefaultLanguage()) : List.of("en");
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private String resolveDefaultLanguage(Tenant tenant, List<String> languages) {
        String def = tenant.getDefaultLanguage();
        if (def != null && !def.isBlank()) return def;
        return languages.isEmpty() ? "en" : languages.get(0);
    }
}