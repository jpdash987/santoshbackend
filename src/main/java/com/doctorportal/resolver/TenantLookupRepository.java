package com.doctorportal.resolver;

import com.doctorportal.entity.User;
import com.doctorportal.resolver.TenantByMobileProjection;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

/**
 * MySQL variant: normalize mobile with REPLACE chain and convert BINARY(16) UUID to string via BIN_TO_UUID.
 */
public interface TenantLookupRepository extends Repository<User, UUID> {

    @Query(value = """
        SELECT t.domain AS domain, BIN_TO_UUID(t.id) AS tenantId
        FROM users u
        JOIN tenants t ON t.id = u.tenant_id
        WHERE REPLACE(REPLACE(REPLACE(u.mobile, '+', ''), ' ', ''), '-', '') LIKE CONCAT('%', :mobile)
          AND (t.status IS NULL OR UPPER(t.status) = 'ACTIVE')
        LIMIT 1
        """, nativeQuery = true)
    Optional<TenantByMobileProjection> findTenantByMobile(@Param("mobile") String mobile);
}