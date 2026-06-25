package com.expensetracker.controller;

import com.expensetracker.dto.request.LoginRequest;
import com.expensetracker.dto.request.RegisterRequest;
import com.expensetracker.dto.response.AuthResponse;
import com.expensetracker.dto.response.UserResponse;
import com.expensetracker.security.JwtService;
import com.expensetracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication endpoints for the User module.
 * Thin controller: validates input shape (via @Valid), delegates credential
 * checks to UserService, then issues a JWT via JwtService.
 *
 * Deliberately keeps JwtService OUT of UserServiceImpl: token issuance is a
 * web/security concern, not a domain rule, so UserService stays unaware that
 * JWTs even exist. Only this controller bridges the two.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse user = userService.registerUser(request);
        AuthResponse response = buildAuthResponse(user);
        // 201 Created is the correct status for a successful resource-creating POST
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        UserResponse user = userService.loginUser(request);
        AuthResponse response = buildAuthResponse(user);
        // 200 OK - login doesn't create a resource, it just confirms identity and issues a token.
        return ResponseEntity.ok(response);
    }

    private AuthResponse buildAuthResponse(UserResponse user) {
        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .user(user)
                .build();
    }
}
