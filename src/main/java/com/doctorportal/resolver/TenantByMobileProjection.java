package com.doctorportal.resolver;



import java.util.UUID;

public interface TenantByMobileProjection {
    String getDomain();
    String getTenantId();;
}