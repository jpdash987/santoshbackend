package com.doctorportal.repository;

import com.doctorportal.entity.DoctorClinic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DoctorClinicRepository extends JpaRepository<DoctorClinic, UUID> {

    // Needed by AvailabilityService
    List<DoctorClinic> findByDoctorIdAndTenantId(UUID doctorId, UUID tenantId);
    Optional<DoctorClinic> findFirstByTenantIdAndClinicIdOrderByCreatedAtAsc(UUID tenantId, UUID clinicId);
    // Optional helper if you ever need by clinic set
    List<DoctorClinic> findByClinicIdInAndTenantId(List<UUID> clinicIds, UUID tenantId);

}