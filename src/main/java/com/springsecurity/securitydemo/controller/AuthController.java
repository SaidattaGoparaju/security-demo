package com.springsecurity.securitydemo.controller;

import com.springsecurity.securitydemo.dto.ApiResponse;
import com.springsecurity.securitydemo.dto.AuthResponse;
import com.springsecurity.securitydemo.dto.LoginRequest;
import com.springsecurity.securitydemo.dto.RegisterRequest;
import com.springsecurity.securitydemo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Public endpoints — no JWT needed.
 * Anyone can call /api/auth/register and /api/auth/login.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@RequestBody RegisterRequest request) {
        try {
            String msg = userService.register(request);
            return ResponseEntity.ok(ApiResponse.ok(msg));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            AuthResponse response = userService.login(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid username or password"));
        }
    }
}
