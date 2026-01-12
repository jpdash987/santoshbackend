package com.doctorportal.config;

import com.doctorportal.service.TenantService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WebConfig {

    // You likely already have these for your existing TenantFilter
    @Value("${admin.host:admin.local}")
    private String adminHost;

    @Value("${tenant.allowHeaderOverride:false}")
    private boolean allowHeaderOverride;

    @Value("${tenant.headerOverride.onlyForIpHosts:true}")
    private boolean headerOverrideOnlyForIpHost;

    // Existing TenantFilter bean (keep as is)
    @Bean
    public FilterRegistrationBean<TenantFilter> tenantFilter(TenantService tenantService) {
        FilterRegistrationBean<TenantFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new TenantFilter(tenantService, adminHost, allowHeaderOverride, headerOverrideOnlyForIpHost));
        registration.addUrlPatterns("/*");
        registration.setOrder(1); // run after the public filter
        return registration;
    }

    // NEW: public filter for /api/public

}