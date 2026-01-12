package com.doctorportal.common;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BcryptVerifyTest {
    @Test
    void verifyAdmin() {
        var enc = new BCryptPasswordEncoder();
        System.out.println("admin matches? " +
                enc.matches("admin123", "$2a$10$TqWQNTDqZbV0lFyE5bVDP.k6u3gX6mSNiG1b9qGzoi6RnUmE.5tsK"));
    }

    @Test
    void verifyDoctor() {
        var enc = new BCryptPasswordEncoder();
        System.out.println("doctor matches? " +
                enc.matches("test1234", "$2a$10$ncybJPSwCVY7EAG0RYUW7.aTTFOsjpY9tms1v4S/CnhUnwe37T.r6"));
    }
}