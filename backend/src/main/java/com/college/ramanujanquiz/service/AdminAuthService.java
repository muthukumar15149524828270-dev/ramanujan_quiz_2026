package com.college.ramanujanquiz.service;

import com.college.ramanujanquiz.dto.AdminLoginRequest;
import com.college.ramanujanquiz.dto.AdminLoginResponse;
import com.college.ramanujanquiz.entity.AdminUser;
import com.college.ramanujanquiz.exception.ApiException;
import com.college.ramanujanquiz.repository.AdminUserRepository;
import com.college.ramanujanquiz.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AdminAuthService {
    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AdminAuthService(AdminUserRepository adminUserRepository,
                            PasswordEncoder passwordEncoder,
                            JwtService jwtService) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AdminLoginResponse login(AdminLoginRequest req) {
        AdminUser admin = adminUserRepository.findByUsernameIgnoreCase(req.username().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS",
                        "Invalid username or password."));

        if (!admin.isActive() || !passwordEncoder.matches(req.password(), admin.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS",
                    "Invalid username or password.");
        }

        admin.setLastLoginAt(Instant.now());
        adminUserRepository.save(admin);

        JwtService.TokenResult token = jwtService.generateAdminToken(admin.getId(), admin.getUsername(), admin.getRole());
        return new AdminLoginResponse(token.token(), admin.getUsername(), admin.getFullName(), admin.getRole(), token.expiresAt());
    }
}
