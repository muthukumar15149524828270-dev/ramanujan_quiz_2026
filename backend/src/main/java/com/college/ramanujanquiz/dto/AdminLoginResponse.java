package com.college.ramanujanquiz.dto;

import java.time.Instant;

public record AdminLoginResponse(
        String token,
        String username,
        String fullName,
        String role,
        Instant expiresAt
) {}
