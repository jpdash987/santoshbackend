package com.doctorportal.dto;

public class LoginRequest {
    // You can send either mobile OR usernameOrMobile; mobile kept for backward compatibility.
    private String mobile;
    private String usernameOrMobile;
    private String password;

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getUsernameOrMobile() { return usernameOrMobile; }
    public void setUsernameOrMobile(String usernameOrMobile) { this.usernameOrMobile = usernameOrMobile; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}