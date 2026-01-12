package com.doctorportal.controller;

import com.doctorportal.dto.DoctorProfileResponse;
import com.doctorportal.dto.DoctorProfileUpdateRequest;
import com.doctorportal.service.DoctorProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/doctor/profile")
public class DoctorProfileController {

    private final DoctorProfileService doctorProfileService;

    public DoctorProfileController(DoctorProfileService doctorProfileService) {
        this.doctorProfileService = doctorProfileService;
    }

    /**
     * Get doctor profile
     * Example: GET /api/doctor/profile?doctorId={doctorId}
     */
    @GetMapping
    public ResponseEntity<DoctorProfileResponse> getProfile(
            @RequestParam UUID doctorId
    ) {
        DoctorProfileResponse resp = doctorProfileService.getProfile(doctorId);
        return ResponseEntity.ok(resp);
    }

    /**
     * Update doctor profile (partial update)
     * Example: PUT /api/doctor/profile?doctorId={doctorId}
     */
    @PutMapping
    public ResponseEntity<DoctorProfileResponse> updateProfile(
            @RequestParam UUID doctorId,
            @RequestBody DoctorProfileUpdateRequest req
    ) {
        DoctorProfileResponse resp = doctorProfileService.updateProfile(doctorId, req);
        return ResponseEntity.ok(resp);
    }
}