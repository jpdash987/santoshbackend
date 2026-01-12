package com.doctorportal.controller;

import com.doctorportal.dto.*;
import com.doctorportal.service.PrescriptionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/doctor")
@CrossOrigin(origins = "http://localhost:5173")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    // GET existing prescription or blank form for an appointment
    @GetMapping("/appointments/{appointmentId}/prescription")
    public ResponseEntity<PrescriptionResponse> get(@PathVariable UUID appointmentId) {
        return ResponseEntity.ok(prescriptionService.getPrescription(appointmentId));
    }

    // CREATE / UPDATE prescription for an appointment
    @PostMapping("/appointments/{appointmentId}/prescription")
    public ResponseEntity<PrescriptionResponse> save(@PathVariable UUID appointmentId,
                                                     @RequestBody PrescriptionRequest request) {
        return ResponseEntity.ok(prescriptionService.saveOrUpdate(appointmentId, request));
    }

    // PRINT (merged HTML for an appointment prescription)
    @GetMapping("/appointments/{appointmentId}/prescription/print")
    public ResponseEntity<PrintablePrescriptionDto> print(@PathVariable UUID appointmentId) {
        return ResponseEntity.ok(prescriptionService.generatePrintable(appointmentId));
    }

    // PDF by prescriptionId
    @GetMapping("/prescriptions/{prescriptionId}/pdf")
    public ResponseEntity<byte[]> pdfByPrescription(@PathVariable UUID prescriptionId) {
        return prescriptionService.generatePdfByPrescriptionId(prescriptionId);
    }

    // PDF shortcut by appointmentId
    @GetMapping("/appointments/{appointmentId}/prescription/pdf")
    public ResponseEntity<byte[]> pdfByAppointment(@PathVariable UUID appointmentId) {
        return prescriptionService.generatePdfByAppointmentId(appointmentId);
    }

    // List all prescriptions for a patient by mobile (doctor context)
    @GetMapping("/prescriptions")
    public ResponseEntity<List<PrescriptionListItemDto>> listByMobile(@RequestParam String mobile) {
        return ResponseEntity.ok(prescriptionService.listByMobile(mobile));
    }
}