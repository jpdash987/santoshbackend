package com.doctorportal.repository;

import com.doctorportal.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface LocationRepository extends JpaRepository<Location, UUID> {


    @Query("""
    select distinct l
    from Location l
    join Clinic c on c.locationId = l.id and c.tenantId = l.tenantId
    join DoctorClinic dc on dc.clinicId = c.id and dc.tenantId = l.tenantId
    where l.tenantId = :tenantId and dc.doctorId = :doctorId
    """)
    List<Location> findLocationsForDoctor(UUID tenantId, UUID doctorId);}