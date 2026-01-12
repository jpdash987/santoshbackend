package com.doctorportal.dto;

import java.util.UUID;

public class PrintablePrescriptionDto {
    private UUID prescriptionId;
    private UUID appointmentId;
    private String html; // merged header + body + footer

    public UUID getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(UUID prescriptionId) { this.prescriptionId = prescriptionId; }
    public UUID getAppointmentId() { return appointmentId; }
    public void setAppointmentId(UUID appointmentId) { this.appointmentId = appointmentId; }
    public String getHtml() { return html; }
    public void setHtml(String html) { this.html = html; }
}