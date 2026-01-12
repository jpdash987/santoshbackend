package com.doctorportal.resolver;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TenantResolverService {

    private final TenantLookupRepository repo;

    @Value("${resolver.scheme:http}")
    private String scheme;

    @Value("${resolver.port:8080}")
    private String port;

    public TenantResolverService(TenantLookupRepository repo) {
        this.repo = repo;
    }

    public ResolveTenantResponse resolveByMobile(String rawMobile) {
        String mobile = normalize(rawMobile);
        System.out.println("[resolver] looking up tenant for mobileDigits=" + mobile);

        Optional<TenantByMobileProjection> opt = repo.findTenantByMobile(mobile);
        return opt.map(p -> new ResolveTenantResponse(
                        buildBaseUrl(p.getDomain()),
                        p.getTenantId() // already a String from BIN_TO_UUID
                ))
                .orElse(null);
    }

    private String buildBaseUrl(String domain) {
        if (domain == null || domain.isBlank()) return null;
        String portPart = (port == null || port.isBlank()) ? "" : ":" + port.trim();
        return scheme.trim() + "://" + domain.trim() + portPart;
    }

    private static String normalize(String m) {
        return m == null ? "" : m.replaceAll("\\D", "");
    }
}