package com.doctorportal.controller;


import com.doctorportal.dto.AdminCreateDoctorRequest;
import com.doctorportal.dto.AdminDoctorResponse;
import com.doctorportal.dto.AdminSetupClinicsRequest;
import com.doctorportal.service.AdminDoctorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminDoctorController {

    private final AdminDoctorService adminDoctorService;

    public AdminDoctorController(AdminDoctorService adminDoctorService) {
        this.adminDoctorService = adminDoctorService;
    }

    // POST /api/admin/tenants/{tenantId}/doctors
    @PostMapping("/doctors")
    public ResponseEntity<AdminDoctorResponse> createTenantAndDoctor(
            @RequestBody AdminCreateDoctorRequest request) {

        AdminDoctorResponse response = adminDoctorService.createTenantAndDoctor(request);
        return ResponseEntity.ok(response);
    }


    @PostMapping("/tenants/{tenantId}/locations-and-clinics")
    public ResponseEntity<Void> setupLocationsAndClinics(
            @PathVariable UUID tenantId,
            @RequestBody AdminSetupClinicsRequest request) {

        adminDoctorService.setupLocationsAndClinics(tenantId, request);
        return ResponseEntity.noContent().build();
    }


}