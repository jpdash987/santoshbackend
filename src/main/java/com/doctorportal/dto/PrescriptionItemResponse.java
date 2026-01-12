package com.doctorportal.dto;

public class PrescriptionItemResponse {

    private String medicineName;
    private String dosage;
    private String duration;
    private String instructions;

    public PrescriptionItemResponse() {
    }

    public PrescriptionItemResponse(String medicineName, String dosage, String duration, String instructions) {
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.duration = duration;
        this.instructions = instructions;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getDosage() {
        return dosage;
    }

    public String getDuration() {
        return duration;
    }

    public String getInstructions() {
        return instructions;
    }
}