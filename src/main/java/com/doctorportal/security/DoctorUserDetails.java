package com.doctorportal.security;

import com.doctorportal.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class DoctorUserDetails implements UserDetails {

    private final UUID id;
    private final String mobile;
    private final String passwordHash;
    private final String role;

    public DoctorUserDetails(User user) {
        this.id = user.getId();
        this.mobile = user.getMobile();
        this.passwordHash = user.getPasswordHash();
        this.role = user.getRole();
    }

    public UUID getId() {
        return id;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // role is "DOCTOR" in your DB; Spring expects "ROLE_DOCTOR"
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        // we use mobile as username for authentication
        return mobile;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}