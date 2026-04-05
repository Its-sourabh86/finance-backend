package com.finence.controller;

import com.finence.dto.ApiResponse;
import com.finence.dto.AuthResponse;
import com.finence.dto.LoginRequest;
import com.finence.dto.RegisterRequest;
import com.finence.dto.UserResponse;
import com.finence.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * POST /api/auth/register
     * Public endpoint — koi bhi apna account bana sakta hai.
     * Sirf account create hota hai, JWT token NAHI milta.
     * Login karne ke baad token milega.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        UserResponse user = authService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Registration successful! Please login to get your token.",
                        user
                ));
    }

    /**
     * POST /api/auth/login
     * Public endpoint — Login karo, JWT token milega.
     * Token ko baad mein Authorization: Bearer <token> header mein bhejo.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse authResponse = authService.login(request);
        return ResponseEntity.ok(
                ApiResponse.success("Login successful", authResponse)
        );
    }
}