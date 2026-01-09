package com.example.library.auth.controller;

import com.example.library.auth.dto.AuthDtos;
import com.example.library.auth.service.AuthService;
import com.example.library.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<AuthDtos.UserProfile> register(@RequestBody @Valid AuthDtos.RegisterRequest req) {
        return ApiResponse.created(authService.register(req), "User registered successfully");
    }

    @PostMapping("/login")
    public ApiResponse<AuthDtos.AuthResponse> login(@RequestBody @Valid AuthDtos.LoginRequest req) {
        return ApiResponse.ok(authService.login(req, expirationMs));
    }

    // 供其它服务/网关校验用户信息（生产环境建议内部鉴权）
    @GetMapping("/me")
    public ApiResponse<AuthDtos.UserProfile> me(@RequestHeader("X-User-Name") String username) {
        return ApiResponse.ok(authService.getByUsername(username));
    }
}
