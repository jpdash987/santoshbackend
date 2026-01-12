package com.doctorportal.repository;

import com.doctorportal.tenant.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    Optional<Tenant> findByDomainIgnoreCase(String domain);
    Optional<Tenant> findFirstByDomain(String domain);
    Optional<Tenant> findBySlugIgnoreCase(String slug);
}