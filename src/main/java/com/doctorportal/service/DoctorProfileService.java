package com.doctorportal.service;

import com.doctorportal.config.TenantContext;
import com.doctorportal.dto.DoctorProfileResponse;
import com.doctorportal.dto.DoctorProfileUpdateRequest;
import com.doctorportal.entity.User;
import com.doctorportal.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DoctorProfileService {

    private final UserRepository userRepository;

    public DoctorProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public DoctorProfileResponse getProfile(UUID doctorId) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new IllegalStateException("Tenant not resolved");
        }

        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        if (!tenantId.equals(doctor.getTenantId())) {
            throw new IllegalArgumentException("Doctor does not belong to this tenant");
        }
        if (!"DOCTOR".equalsIgnoreCase(doctor.getRole())) {
            throw new IllegalArgumentException("User is not a doctor");
        }

        return new DoctorProfileResponse(
                doctor.getId(),
                doctor.getTenantId(),
                doctor.getName(),
                doctor.getEmail(),
                doctor.getMobile(),
                doctor.getGender(),
                doctor.getDateOfBirth(),
                doctor.getDistrict(),
                doctor.getCity(),
                doctor.getState()
        );
    }

    @Transactional
    public DoctorProfileResponse updateProfile(UUID doctorId, DoctorProfileUpdateRequest req) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new IllegalStateException("Tenant not resolved");
        }

        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        if (!tenantId.equals(doctor.getTenantId())) {
            throw new IllegalArgumentException("Doctor does not belong to this tenant");
        }
        if (!"DOCTOR".equalsIgnoreCase(doctor.getRole())) {
            throw new IllegalArgumentException("User is not a doctor");
        }

        if (req.getName() != null) {
            doctor.setName(req.getName());
        }
        if (req.getEmail() != null) {
            doctor.setEmail(req.getEmail());
        }
        if (req.getMobile() != null) {
            doctor.setMobile(req.getMobile());
        }
        if (req.getGender() != null) {
            doctor.setGender(req.getGender());
        }
        if (req.getDateOfBirth() != null) {
            doctor.setDateOfBirth(req.getDateOfBirth());
        }
        if (req.getDistrict() != null) {
            doctor.setDistrict(req.getDistrict());
        }
        if (req.getCity() != null) {
            doctor.setCity(req.getCity());
        }
        if (req.getState() != null) {
            doctor.setState(req.getState());
        }

        doctor = userRepository.save(doctor);

        return new DoctorProfileResponse(
                doctor.getId(),
                doctor.getTenantId(),
                doctor.getName(),
                doctor.getEmail(),
                doctor.getMobile(),
                doctor.getGender(),
                doctor.getDateOfBirth(),
                doctor.getDistrict(),
                doctor.getCity(),
                doctor.getState()
        );
    }
}