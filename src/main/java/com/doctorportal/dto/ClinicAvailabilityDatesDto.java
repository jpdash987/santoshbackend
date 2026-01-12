package com.doctorportal.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class ClinicAvailabilityDatesDto {

    public static class DateWindow {
        private LocalDate date;
        private LocalTime startTime;
        private LocalTime endTime;

        public DateWindow(LocalDate date, LocalTime startTime, LocalTime endTime) {
            this.date = date;
            this.startTime = startTime;
            this.endTime = endTime;
        }
        public LocalDate getDate() { return date; }
        public LocalTime getStartTime() { return startTime; }
        public LocalTime getEndTime() { return endTime; }
    }

    private UUID clinicId;
    private UUID doctorClinicId;
    private String clinicName;
    private List<DateWindow> dates;

    public ClinicAvailabilityDatesDto(UUID clinicId, UUID doctorClinicId, String clinicName, List<DateWindow> dates) {
        this.clinicId = clinicId;
        this.doctorClinicId = doctorClinicId;
        this.clinicName = clinicName;
        this.dates = dates;
    }

    public UUID getClinicId() { return clinicId; }
    public UUID getDoctorClinicId() { return doctorClinicId; }
    public String getClinicName() { return clinicName; }
    public List<DateWindow> getDates() { return dates; }
}