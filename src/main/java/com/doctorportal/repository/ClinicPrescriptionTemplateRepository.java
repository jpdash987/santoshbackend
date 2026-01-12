package com.doctorportal.repository;

import com.doctorportal.entity.ClinicPrescriptionTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClinicPrescriptionTemplateRepository extends JpaRepository<ClinicPrescriptionTemplate, UUID> {
    Optional<ClinicPrescriptionTemplate> findFirstByTenantIdAndClinicId(UUID tenantId, UUID clinicId);

    Optional<ClinicPrescriptionTemplate> findFirstByTenantIdAndClinicIdAndDoctorId(
            UUID tenantId, UUID clinicId, UUID doctorId);

    Optional<ClinicPrescriptionTemplate> findFirstByTenantIdAndClinicIdAndDoctorIdIsNull(
            UUID tenantId, UUID clinicId);

}