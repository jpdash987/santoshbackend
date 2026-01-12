package com.doctorportal.controller;

;
import com.doctorportal.config.TenantContext;
import com.doctorportal.dto.*;
import com.doctorportal.entity.User;
import com.doctorportal.repository.UserRepository;
import com.doctorportal.service.DoctorService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/doctor")
@CrossOrigin(origins = "http://localhost:5173")
public class DoctorController {
    private final DoctorService doctorClinicService;
    private final UserRepository userRepository;
    public DoctorController(DoctorService doctorClinicService, UserRepository userRepository) {
        this.doctorClinicService = doctorClinicService;
        this.userRepository = userRepository;
    }

    @GetMapping("/locations")
    public ResponseEntity<List<LocationResponseDto>> getMyLocations() {
        return ResponseEntity.ok(doctorClinicService.getMyLocations());
    }

    @GetMapping("/clinics")
    public ResponseEntity<List<ClinicDto>> getMyClinics(
            @RequestParam(value = "locationId", required = false) UUID locationId) {

        return ResponseEntity.ok(doctorClinicService.getMyClinics(locationId));
    }

    @GetMapping("/dashboard/today")
    public ResponseEntity<List<DoctorAppointmentDto>> today() {
        return ResponseEntity.ok(doctorClinicService.getTodaysAppointments());
    }

    // Filter search: district, clinicName, date
    @GetMapping("/appointments")
    public ResponseEntity<List<DoctorAppointmentDto>> search(
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String clinicName,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(doctorClinicService.searchAppointments(district, clinicName, date));
    }
    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        if (auth == null || auth.getName() == null) return ResponseEntity.status(401).build();
        UUID tenantId = TenantContext.getTenantId();
        String login = auth.getName();

        Optional<User> u = userRepository.findFirstByTenantIdAndUsername(tenantId, login)
                .or(() -> userRepository.findFirstByTenantIdAndMobile(tenantId, login));

        return u.<ResponseEntity<?>>map(user -> ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "mobile", user.getMobile(),
                "role", user.getRole()
        ))).orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Doctor not found")));
    }

}