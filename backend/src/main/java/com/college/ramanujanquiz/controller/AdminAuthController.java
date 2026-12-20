package com.college.ramanujanquiz.controller;

import com.college.ramanujanquiz.dto.AdminLoginRequest;
import com.college.ramanujanquiz.dto.AdminLoginResponse;
import com.college.ramanujanquiz.service.AdminAuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {
    private final AdminAuthService adminAuthService;

    public AdminAuthController(AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    @PostMapping("/login")
    public AdminLoginResponse login(@Valid @RequestBody AdminLoginRequest req) {
        return adminAuthService.login(req);
    }
}
