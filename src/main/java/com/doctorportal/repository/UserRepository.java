package com.doctorportal.repository;

import com.doctorportal.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findFirstByMobile(String mobile);
    Optional<User> findFirstByTenantIdAndRole(UUID tenantId, String role);
    Optional<User> findFirstByTenantIdAndMobile(UUID tenantId, String mobile);
    Optional<User> findFirstByUsername(String username);
    boolean existsByTenantIdAndMobile(UUID tenantId, String mobile); // ensure no duplicate in same clinic
    Optional<User> findFirstByTenantIdAndRoleAndMobile(UUID tenantId, String role, String mobile);
    Optional<User> findFirstByTenantIdAndUsername(UUID tenantId, String username);
    @Query("""
        select u.tenantId
        from User u
        where u.mobile = :mobile
           or u.username = :username
    """)
    Optional<UUID> findTenantIdByMobileOrUsername(
            @Param("mobile") String mobile,
            @Param("username") String username
    );
}