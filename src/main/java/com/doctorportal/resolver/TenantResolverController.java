package com.doctorportal.resolver;

import com.doctorportal.resolver.TenantResolverService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
public class TenantResolverController {

    private final TenantResolverService service;

    public TenantResolverController(TenantResolverService service) {
        this.service = service;
    }

    @GetMapping("/resolve-tenant")
    public ResponseEntity<?> resolveTenant(@RequestParam("mobile") String mobileRaw) {
        String mobile = (mobileRaw == null ? "" : mobileRaw).replaceAll("\\D", "");
        if (mobile.isEmpty()) {
            return ResponseEntity.badRequest().body(new Message("mobile is required"));
        }
        ResolveTenantResponse result = service.resolveByMobile(mobile);
        if (result == null || result.baseUrl() == null) {
            return ResponseEntity.status(404).body(new Message("tenant not found"));
        }
        return ResponseEntity.ok(result);
    }

    public record Message(String message) {}
}