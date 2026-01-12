package com.doctorportal.dto;

import java.util.UUID;

public class DoctorRegistrationResponse {

    private UUID userId;
    private UUID tenantId;
    private String role;
    private String name;
    private String mobile;

    public DoctorRegistrationResponse(UUID userId,
                                      UUID tenantId,
                                      String role,
                                      String name,
                                      String mobile) {
        this.userId = userId;
        this.tenantId = tenantId;
        this.role = role;
        this.name = name;
        this.mobile = mobile;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getRole() {
        return role;
    }

    public String getName() {
        return name;
    }

    public String getMobile() {
        return mobile;
    }
}