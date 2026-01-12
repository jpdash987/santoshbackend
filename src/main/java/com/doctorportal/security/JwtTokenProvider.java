package com.doctorportal.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.SignatureAlgorithm;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

public class JwtTokenProvider {

    private final SecretKey key;
    private final long expirationSeconds;

    public JwtTokenProvider(String base64Secret, long expirationSeconds) {
        // base64Secret should be >= 256 bits when decoded for HS256 (i.e. 32 raw bytes)
        byte[] raw = Decoders.BASE64.decode(base64Secret);
        this.key = Keys.hmacShaKeyFor(raw);
        this.expirationSeconds = expirationSeconds;
    }

    public String generateToken(String subject, UUID userId, UUID tenantId, String role) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(expirationSeconds);
        return Jwts.builder()
                .setSubject(subject)                                  // NOT subject()
                .claim("uid", userId.toString())
                .claim("tid", tenantId.toString())
                .claim("role", role)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }
}