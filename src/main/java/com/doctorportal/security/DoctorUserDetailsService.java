package com.doctorportal.security;

import com.doctorportal.entity.User;
import com.doctorportal.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public DoctorUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        User user = userRepository.findFirstByMobile(login)
                .or(() -> userRepository.findFirstByUsername(login))

                .orElseThrow(() -> new UsernameNotFoundException("User not found with mobile: " + login));

        // Map DB role (e.g. ADMIN, DOCTOR, PATIENT, STAFF) to Spring authority ROLE_<ROLE>
        String role = user.getRole();
        if (role == null || role.isBlank()) {
            throw new UsernameNotFoundException("User has no role");
        }

        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role.toUpperCase());

        // If you still need doctor-specific fields, create a custom UserDetails wrapper.
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getMobile())     // use mobile as principal
                .password(user.getPasswordHash())   // must be already BCrypt-hashed
                .authorities(List.of(authority))
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
}