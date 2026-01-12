package com.doctorportal.repository;

import com.doctorportal.entity.Clinic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ClinicRepository extends JpaRepository<Clinic, UUID> {
    @Query("""
        select c
        from Clinic c
        join DoctorClinic dc on dc.clinicId = c.id and dc.tenantId = c.tenantId
        where c.tenantId = :tenantId
          and dc.doctorId = :doctorId
          and (:locationId is null or c.locationId = :locationId)
        """)
    List<Clinic> findClinicsForDoctor(UUID tenantId, UUID doctorId, UUID locationId);
    List<Clinic> findByTenantIdAndLocationId(UUID tenantId, UUID locationId);
    List<Clinic> findByTenantIdOrderByNameAsc(UUID tenantId);
    @Query("select c from Clinic c left join fetch c.location where c.tenantId = :tenantId order by c.name asc")
    List<Clinic> findByTenantIdWithLocation(UUID tenantId);

}