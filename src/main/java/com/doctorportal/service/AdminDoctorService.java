package com.doctorportal.service;

import com.doctorportal.dto.*;
import com.doctorportal.entity.Clinic;
import com.doctorportal.entity.DoctorClinic;
import com.doctorportal.entity.Location;
import com.doctorportal.entity.User;
import com.doctorportal.repository.*;
import com.doctorportal.tenant.Tenant;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AdminDoctorService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final LocationRepository locationRepository;
    private final ClinicRepository clinicRepository;
    private final DoctorClinicRepository doctorClinicRepository;

    public AdminDoctorService(UserRepository userRepository,
                              TenantRepository tenantRepository,
                              PasswordEncoder passwordEncoder, ClinicRepository clinicRepository, LocationRepository locationRepository, ClinicRepository clinicRepository1, DoctorClinicRepository doctorClinicRepository) {
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
        this.passwordEncoder = passwordEncoder;
        this.locationRepository = locationRepository;
        this.clinicRepository = clinicRepository1;
        this.doctorClinicRepository = doctorClinicRepository;
    }

    public AdminDoctorResponse createTenantAndDoctor(AdminCreateDoctorRequest req) {
        // Basic validation
        if (req.getName() == null || req.getMobile() == null || req.getPassword() == null) {
            throw new IllegalArgumentException("name, mobile and password are required");
        }
        if (req.getSlug() == null || req.getDomain() == null) {
            throw new IllegalArgumentException("slug and domain are required");
        }

        // 1) Create tenant (clinic)
        Tenant tenant = new Tenant();
        tenant.setName(req.getName() + " Clinic");   // or just req.getName()
        tenant.setSlug(req.getSlug());
        tenant.setDomain(req.getDomain());
        tenant.setStatus("ACTIVE");

        Tenant savedTenant = tenantRepository.save(tenant);
        UUID tenantId = savedTenant.getId();

        // 2) Ensure no duplicate mobile in this tenant
        if (userRepository.existsByTenantIdAndMobile(tenantId, req.getMobile())) {
            throw new IllegalArgumentException("User with this mobile already exists for this tenant");
        }

        // 3) Create doctor user
        User user = new User();
        user.setTenantId(tenantId);
        user.setRole("DOCTOR");
        user.setUsername(req.getUsername());
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setMobile(req.getMobile());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setVerified(true);

        User savedUser = userRepository.save(user);

        // 4) Return response using existing AdminDoctorResponse
        return new AdminDoctorResponse(
                savedUser.getId(),
                savedUser.getTenantId(),
                savedUser.getRole(),
                savedUser.getName(),
                savedUser.getMobile()
        );
    }
    public void setupLocationsAndClinics(UUID tenantId, AdminSetupClinicsRequest req) {
        // validate tenant
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));

        // validate doctor
        if (req.getDoctorId() == null) {
            throw new IllegalArgumentException("doctorId is required");
        }
        User doctor = userRepository.findById(req.getDoctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found: " + req.getDoctorId()));
        if (!"DOCTOR".equalsIgnoreCase(doctor.getRole())) {
            throw new IllegalArgumentException("User is not a doctor");
        }
        if (!tenantId.equals(doctor.getTenantId())) {
            throw new IllegalArgumentException("Doctor does not belong to this tenant");
        }

        if (req.getLocations() == null || req.getLocations().isEmpty()) {
            throw new IllegalArgumentException("locations list is required");
        }

        for (LocationDto locDto : req.getLocations()) {
            // 1) create location
            Location loc = new Location();
            loc.setTenantId(tenantId);
            loc.setName(locDto.getName());
            loc.setAddress(locDto.getAddress());
            loc.setCity(locDto.getCity());
            loc.setState(locDto.getState());

            Location savedLoc = locationRepository.save(loc);

            // 2) clinics under this location
            if (locDto.getClinics() != null) {
                for (ClinicDto clinicDto : locDto.getClinics()) {
                    Clinic clinic = new Clinic();
                    clinic.setTenantId(tenantId);
                    clinic.setLocationId(savedLoc.getId());
                    clinic.setName(clinicDto.getName());
                    clinic.setAddress(clinicDto.getAddress());

                    Clinic savedClinic = clinicRepository.save(clinic);

                    // 3) doctor_clinics mapping
                    DoctorClinic dc = new DoctorClinic();
                    dc.setTenantId(tenantId);
                    dc.setDoctorId(doctor.getId());
                    dc.setClinicId(savedClinic.getId());

                    doctorClinicRepository.save(dc);
                }
            }
        }
    }
}