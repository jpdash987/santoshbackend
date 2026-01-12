package com.doctorportal.dto;

import java.util.UUID;

public class ClinicPublicDto {
    private UUID id;              // clinicId
    private String clinic;        // clinic name
    private String location;      // location label (Location.name or Clinic.address)
    private String scheduleLabel; // optional (fill if you store timing rules)
    private UUID doctorId;        // mapping doctor (optional)
    private UUID doctorClinicId;  // mapping id (optional)

    public ClinicPublicDto(UUID id, String clinic, String location, String scheduleLabel, UUID doctorId, UUID doctorClinicId) {
        this.id = id;
        this.clinic = clinic;
        this.location = location;
        this.scheduleLabel = scheduleLabel;
        this.doctorId = doctorId;
        this.doctorClinicId = doctorClinicId;
    }

    public UUID getId() { return id; }
    public String getClinic() { return clinic; }
    public String getLocation() { return location; }
    public String getScheduleLabel() { return scheduleLabel; }
    public UUID getDoctorId() { return doctorId; }
    public UUID getDoctorClinicId() { return doctorClinicId; }
}