package com.doctorportal.repository;

import com.doctorportal.entity.AvailabilityRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AvailabilityRuleRepository extends JpaRepository<AvailabilityRule, UUID> {

    List<AvailabilityRule> findByTenantIdAndDoctorClinicIdAndIsActiveTrue(UUID tenantId, UUID doctorClinicId);

    List<AvailabilityRule> findByDoctorClinicIdInAndIsActiveTrue(List<UUID> doctorClinicIds);
}