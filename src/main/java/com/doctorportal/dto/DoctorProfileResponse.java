package com.doctorportal.dto;

import java.time.LocalDate;
import java.util.UUID;

public class DoctorProfileResponse {

    private UUID id;
    private UUID tenantId;
    private String name;
    private String email;
    private String mobile;
    private String gender;
    private LocalDate dateOfBirth;
    private String district;
    private String city;
    private String state;

    public DoctorProfileResponse() {
    }

    public DoctorProfileResponse(UUID id, UUID tenantId, String name, String email, String mobile,
                                 String gender, LocalDate dateOfBirth,
                                 String district, String city, String state) {
        this.id = id;
        this.tenantId = tenantId;
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.district = district;
        this.city = city;
        this.state = state;
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getMobile() {
        return mobile;
    }

    public String getGender() {
        return gender;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getDistrict() {
        return district;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }
}