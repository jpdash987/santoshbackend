package com.doctorportal.authService;

import com.doctorportal.config.TenantContext;
import com.doctorportal.dto.LoginRequest;
import com.doctorportal.dto.LoginResponse;
import com.doctorportal.entity.User;
import com.doctorportal.repository.UserRepository;
import com.doctorportal.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public LoginResponse login(LoginRequest req) {

        /* --------------------------------------------------
           1️⃣ Validate input
        -------------------------------------------------- */
        String loginValue = firstNonBlank(req.getUsernameOrMobile(), req.getMobile());
        if (loginValue == null || loginValue.isBlank()) {
            throw new IllegalArgumentException("mobile or username is required");
        }
        if (req.getPassword() == null || req.getPassword().isBlank()) {
            throw new IllegalArgumentException("password is required");
        }

        /* --------------------------------------------------
           2️⃣ Resolve tenant safely (NO IllegalStateException)
        -------------------------------------------------- */
        UUID resolvedTenantId = TenantContext.getTenantId();
        if (resolvedTenantId == null) {
            resolvedTenantId = userRepository
                    .findTenantIdByMobileOrUsername(
                            req.getMobile(),
                            req.getUsernameOrMobile()
                    )
                    .orElseThrow(() ->
                            new IllegalArgumentException("Invalid credentials")
                    );
        }

        final UUID tenantId = resolvedTenantId; // 🔥 required for lambdas

        /* --------------------------------------------------
           3️⃣ Tenant-scoped user lookup
        -------------------------------------------------- */
        User user = userRepository
                .findFirstByTenantIdAndMobile(tenantId, loginValue)
                .or(() -> userRepository.findFirstByTenantIdAndUsername(tenantId, loginValue))
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid credentials")
                );

        /* --------------------------------------------------
           4️⃣ Role validation
        -------------------------------------------------- */
        if (!"DOCTOR".equalsIgnoreCase(user.getRole())) {
            throw new IllegalArgumentException("Only doctor logins allowed");
        }

        /* --------------------------------------------------
           5️⃣ Password verification
        -------------------------------------------------- */
        String storedHash = user.getPasswordHash();
        if (storedHash == null || !passwordEncoder.matches(req.getPassword(), storedHash)) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        /* --------------------------------------------------
           6️⃣ Generate JWT
        -------------------------------------------------- */
        String subject = (user.getUsername() != null && !user.getUsername().isBlank())
                ? user.getUsername()
                : user.getMobile();

        String token = jwtTokenProvider.generateToken(
                subject,
                user.getId(),
                tenantId,
                user.getRole()
        );

        /* --------------------------------------------------
           7️⃣ Response
        -------------------------------------------------- */
        return new LoginResponse(
                user.getId(),
                tenantId,
                user.getRole(),
                user.getName(),
                user.getMobile(),
                token,
                jwtTokenProvider.getExpirationSeconds()
        );
    }

    private String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) return a;
        if (b != null && !b.isBlank()) return b;
        return null;
    }
}
