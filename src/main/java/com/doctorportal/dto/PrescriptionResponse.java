package com.doctorportal.dto;

import java.util.List;
import java.util.UUID;

public class PrescriptionResponse {
    private UUID prescriptionId;
    private UUID appointmentId;
    private UUID patientUserId;
    private UUID doctorId;
    private String diagnosis;
    private String notes;
    private boolean exists;
    private List<PrescriptionItemDto> items;

    // getters & setters
    public UUID getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(UUID prescriptionId) { this.prescriptionId = prescriptionId; }
    public UUID getAppointmentId() { return appointmentId; }
    public void setAppointmentId(UUID appointmentId) { this.appointmentId = appointmentId; }
    public UUID getPatientUserId() { return patientUserId; }
    public void setPatientUserId(UUID patientUserId) { this.patientUserId = patientUserId; }
    public UUID getDoctorId() { return doctorId; }
    public void setDoctorId(UUID doctorId) { this.doctorId = doctorId; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public boolean isExists() { return exists; }
    public void setExists(boolean exists) { this.exists = exists; }
    public List<PrescriptionItemDto> getItems() { return items; }
    public void setItems(List<PrescriptionItemDto> items) { this.items = items; }
}