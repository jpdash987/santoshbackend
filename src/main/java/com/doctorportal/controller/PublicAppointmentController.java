package com.doctorportal.controller;

import com.doctorportal.dto.AppointmentRequestDto;
import com.doctorportal.dto.AppointmentResponseDto;
import com.doctorportal.dto.ClinicPublicDto;
import com.doctorportal.dto.PatientLookupResponse;
import com.doctorportal.service.PublicAppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
@CrossOrigin(origins = "http://localhost:5173")
public class PublicAppointmentController {

    private final PublicAppointmentService service;

    public PublicAppointmentController(PublicAppointmentService service) {
        this.service = service;
    }

    // Step: mobile check -> prefill form if exists
    @GetMapping("/patients/lookup")
    public ResponseEntity<PatientLookupResponse> lookup(@RequestParam String mobile) {
        return ResponseEntity.ok(service.lookupByMobile(mobile));
    }

    // Step: book appointment (creates/updates User as patient and inserts Appointment)
    @PostMapping("/appointments")
    public ResponseEntity<AppointmentResponseDto> book(@RequestBody AppointmentRequestDto req) {
        return ResponseEntity.ok(service.book(req));
    }

    @GetMapping("/clinics")
    public ResponseEntity<List<ClinicPublicDto>> clinics() {
        return ResponseEntity.ok(service.getClinics());
    }
}