package com.doctorportal.dto;

import java.util.List;
import java.util.UUID;
import com.doctorportal.dto.LocationDto;
public class AdminSetupClinicsRequest {

    private UUID doctorId;
    private List<LocationDto> locations;

    public UUID getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(UUID doctorId) {
        this.doctorId = doctorId;
    }

    public List<LocationDto> getLocations() {
        return locations;
    }

    public void setLocations(List<LocationDto> locations) {
        this.locations = locations;
    }
}