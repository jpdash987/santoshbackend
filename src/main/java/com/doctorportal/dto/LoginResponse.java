package com.doctorportal.dto;

import java.util.UUID;

public class LoginResponse {

    private UUID userId;
    private UUID tenantId;
    private String role;
    private String name;
    private String mobile;
    private String token;
    private String tokenType;
    private long expiresInSeconds;

    public LoginResponse() {}

    public LoginResponse(UUID userId, UUID tenantId, String role, String name,
                         String mobile, String token, long expiresInSeconds) {
        this.userId = userId;
        this.tenantId = tenantId;
        this.role = role;
        this.name = name;
        this.mobile = mobile;
        this.token = token;
        this.tokenType = "Bearer";
        this.expiresInSeconds = expiresInSeconds;
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getTokenType() { return tokenType; }
    public long getExpiresInSeconds() { return expiresInSeconds; }
    public void setExpiresInSeconds(long expiresInSeconds) { this.expiresInSeconds = expiresInSeconds; }
}