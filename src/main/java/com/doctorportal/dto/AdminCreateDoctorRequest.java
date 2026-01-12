package com.doctorportal.dto;

import java.util.List;
import java.util.UUID;

public class AdminCreateDoctorRequest {

    private String username;   // optional if you rely on mobile
    private String name;
    private String email;
    private String mobile;
    private String password;
    private String slug;
    private String domain;
    private UUID doctorId;              // which doctor to map
    private List<LocationResponseDto> locations;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public UUID getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(UUID doctorId) {
        this.doctorId = doctorId;
    }

    public List<LocationResponseDto> getLocations() {
        return locations;
    }

    public void setLocations(List<LocationResponseDto> locations) {
        this.locations = locations;
    }}