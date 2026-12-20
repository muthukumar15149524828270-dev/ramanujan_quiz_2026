package com.college.ramanujanquiz.security;

import com.college.ramanujanquiz.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long adminExpMinutes;
    private final long studentExpMinutes;

    public JwtService(AppProperties properties) {
        try {
            byte[] raw = properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8);
            // Always derive a uniform 256-bit HMAC key so env secrets of any length work safely
            byte[] hashed = MessageDigest.getInstance("SHA-256").digest(raw);
            this.key = Keys.hmacShaKeyFor(hashed);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize JWT signing key", e);
        }
        this.adminExpMinutes = properties.getJwt().getAdminExpirationMinutes();
        this.studentExpMinutes = properties.getJwt().getStudentExpirationMinutes();
    }

    public record TokenResult(String token, Instant expiresAt) {}

    public TokenResult generateAdminToken(Long adminId, String username, String role) {
        Instant now = Instant.now();
        Instant exp = now.plus(adminExpMinutes, ChronoUnit.MINUTES);
        String token = Jwts.builder()
                .subject(username)
                .claim("typ", "ADMIN")
                .claim("aid", adminId)
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
        return new TokenResult(token, exp);
    }

    public TokenResult generateStudentToken(Long attemptId, Long studentId, String registerNumber) {
        Instant now = Instant.now();
        Instant exp = now.plus(studentExpMinutes, ChronoUnit.MINUTES);
        String token = Jwts.builder()
                .subject(registerNumber)
                .claim("typ", "STUDENT")
                .claim("attemptId", attemptId)
                .claim("studentId", studentId)
                .claim("role", "ROLE_STUDENT")
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
        return new TokenResult(token, exp);
    }

    public Claims parseClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public StudentAttemptAuth extractStudentAttempt(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        Claims claims = parseClaims(token);
        if (claims == null || !"STUDENT".equals(claims.get("typ", String.class))) {
            return null;
        }
        Number attemptId = claims.get("attemptId", Number.class);
        Number studentId = claims.get("studentId", Number.class);
        if (attemptId == null || studentId == null) {
            return null;
        }
        return new StudentAttemptAuth(attemptId.longValue(), studentId.longValue(), claims.getSubject());
    }
}
