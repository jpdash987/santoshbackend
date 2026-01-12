package com.doctorportal.controller;

import com.doctorportal.dto.AvailabilityDatesResponse;
import com.doctorportal.dto.ClinicAvailabilityDatesDto;
import com.doctorportal.service.AvailabilityService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/availability")
@CrossOrigin(origins = "http://localhost:5173")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    // Existing single clinic
    @GetMapping("/dates")
    public ResponseEntity<AvailabilityDatesResponse> getAvailableDates(
            @RequestParam UUID doctorClinicId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ResponseEntity.ok(availabilityService.getAvailableDates(doctorClinicId, from, to));
    }

    // New: grouped by location (doctor scope)
    @GetMapping("/location")
    public ResponseEntity<List<ClinicAvailabilityDatesDto>> getLocationAvailability(
            @RequestParam UUID locationId,
            @RequestParam UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        List<ClinicAvailabilityDatesDto> data =
                availabilityService.getLocationClinicAvailability(locationId, doctorId, from, to);
        return ResponseEntity.ok(data);
    }
}