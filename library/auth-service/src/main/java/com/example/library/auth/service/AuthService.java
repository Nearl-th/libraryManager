package com.example.library.auth.service;

import com.example.library.auth.dto.AuthDtos;
import com.example.library.auth.model.UserAccount;
import com.example.library.auth.repo.UserAccountRepository;
import com.example.library.auth.security.JwtUtil;
import com.example.library.common.exception.ApiException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserAccountRepository repo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserAccountRepository repo, PasswordEncoder encoder, JwtUtil jwtUtil) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthDtos.UserProfile register(AuthDtos.RegisterRequest req) {
        if (repo.existsByUsername(req.username())) {
            throw ApiException.badRequest("username already exists");
        }
        var user = new UserAccount();
        user.setUsername(req.username());
        user.setPasswordHash(encoder.encode(req.password()));
        user.setRole("USER");
        repo.save(user);
        return new AuthDtos.UserProfile(user.getId(), user.getUsername(), user.getRole());
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest req, long expirationMs) {
        var user = repo.findByUsername(req.username())
                .orElseThrow(() -> ApiException.unauthorized("invalid credentials"));
        if (!encoder.matches(req.password(), user.getPasswordHash())) {
            throw ApiException.unauthorized("invalid credentials");
        }
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        return new AuthDtos.AuthResponse(token, expirationMs / 1000);
    }

    public AuthDtos.UserProfile getByUsername(String username) {
        var user = repo.findByUsername(username).orElseThrow(() -> ApiException.notFound("user not found"));
        return new AuthDtos.UserProfile(user.getId(), user.getUsername(), user.getRole());
    }
}
