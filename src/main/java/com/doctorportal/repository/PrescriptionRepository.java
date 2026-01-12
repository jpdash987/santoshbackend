package com.doctorportal.repository;

import com.doctorportal.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {
    Optional<Prescription> findFirstByTenantIdAndAppointmentId(UUID tenantId, UUID appointmentId);

    // List all prescriptions for a patient
    List<Prescription> findByTenantIdAndPatientUserIdOrderByCreatedAtDesc(UUID tenantId, UUID patientUserId);
}