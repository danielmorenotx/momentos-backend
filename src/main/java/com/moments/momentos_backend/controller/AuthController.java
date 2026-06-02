package com.moments.momentos_backend.controller;

import com.moments.momentos_backend.dto.AuthResponse;
import com.moments.momentos_backend.dto.LoginRequest;
import com.moments.momentos_backend.dto.RegisterRequest;
import com.moments.momentos_backend.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * PURPOSE: Expose authentication endpoints.
 * Endpoints:
 *   POST /api/auth/register - Create a new account
 *   POST /api/auth/login    - Get a JWT token
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * @param request The registration data from the request body
     * @return AuthResponse with token
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    /**
     * @param request The login credentials from the request body
     * @return AuthResponse with token
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
