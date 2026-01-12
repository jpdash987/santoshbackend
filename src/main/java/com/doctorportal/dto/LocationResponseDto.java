package com.doctorportal.dto;

import java.util.UUID;

public class LocationResponseDto {
    private UUID id;
    private String name;
    private String address;
    private String city;
    private String state;

    public LocationResponseDto(UUID id, String name, String address, String city, String state) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.city = city;
        this.state = state;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }
}