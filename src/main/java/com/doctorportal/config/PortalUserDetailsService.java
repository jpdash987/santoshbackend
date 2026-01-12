package com.doctorportal.config;

import com.doctorportal.entity.User;
import com.doctorportal.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PortalUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public PortalUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        // Try mobile then username
        Optional<User> opt = userRepository.findFirstByMobile(login);
        if (opt.isEmpty()) {
            opt = userRepository.findFirstByUsername(login);
        }
        User user = opt.orElseThrow(() -> new UsernameNotFoundException("User not found: " + login));

        String role = user.getRole();
        if (role == null || role.isBlank()) {
            throw new UsernameNotFoundException("User has no role");
        }

        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role.toUpperCase());

        return org.springframework.security.core.userdetails.User
                .withUsername(login)
                .password(user.getPasswordHash())  // must be BCrypt
                .authorities(authority)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
}