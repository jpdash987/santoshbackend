package com.doctorportal.dto;

import java.util.List;

public class LocationDto {
    private String name;
    private String address;
    private String city;
    private String state;
    private List<ClinicDto> clinics;   // <-- this is what we use in setup

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public List<ClinicDto> getClinics() {
        return clinics;
    }

    public void setClinics(List<ClinicDto> clinics) {
        this.clinics = clinics;
    }}
