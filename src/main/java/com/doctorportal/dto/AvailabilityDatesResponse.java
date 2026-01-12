package com.doctorportal.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class AvailabilityDatesResponse {

    private UUID doctorClinicId;
    private LocalDate from;
    private LocalDate to;
    private List<LocalDate> enabledDates;
    private UUID clinicId;
    private LocalDate date;

    public AvailabilityDatesResponse(UUID doctorClinicId, LocalDate from, LocalDate to, List<LocalDate> enabledDates) {
        this.doctorClinicId = doctorClinicId;
        this.from = from;
        this.to = to;
        this.enabledDates = enabledDates;
    }

    public UUID getDoctorClinicId() {
        return doctorClinicId;
    }

    public LocalDate getFrom() {
        return from;
    }

    public LocalDate getTo() {
        return to;
    }

    public List<LocalDate> getEnabledDates() {
        return enabledDates;
    }
}