package com.studentmanagement.controller;

import com.studentmanagement.dto.request.LoginRequest;
import com.studentmanagement.dto.request.RegisterRequest;
import com.studentmanagement.dto.response.ApiResponse;
import com.studentmanagement.dto.response.JwtResponse;
import com.studentmanagement.dto.response.MeResponse;
import com.studentmanagement.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication Module", description = "Endpoints for User Registration, Login, and Logout")
public class AuthController {

    private final AuthService authService;

    // Constructor Injection
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Registers a new user (FACULTY or STUDENT) and generates profiles if applicable.")
    public ResponseEntity<ApiResponse<String>> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        authService.registerUser(registerRequest);
        ApiResponse<String> response = ApiResponse.<String>builder()
                .success(true)
                .message("User registered successfully!")
                .data("Profile created matching requested role")
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user", description = "Validates credentials and generates a JWT access token.")
    public ResponseEntity<ApiResponse<JwtResponse>> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse jwtResponse = authService.authenticateUser(loginRequest);
        ApiResponse<JwtResponse> response = ApiResponse.<JwtResponse>builder()
                .success(true)
                .message("User logged in successfully!")
                .data(jwtResponse)
                .build();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout user", description = "Simulates logging out a user by invalidating authorization parameters.")
    public ResponseEntity<ApiResponse<String>> logoutUser() {
        ApiResponse<String> response = ApiResponse.<String>builder()
                .success(true)
                .message("User logged out successfully!")
                .data("Token invalidated successfully")
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get Current User", description = "Returns the authenticated user's profile, role, and linked student/faculty ID.")
    public ResponseEntity<ApiResponse<MeResponse>> getCurrentUser() {
        MeResponse me = authService.getCurrentUser();
        ApiResponse<MeResponse> response = ApiResponse.<MeResponse>builder()
                .success(true)
                .message("Current user retrieved successfully")
                .data(me)
                .build();
        return ResponseEntity.ok(response);
    }
}
