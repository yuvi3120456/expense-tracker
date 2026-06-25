package com.expensetracker.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Returned by both /api/auth/register and /api/auth/login.
 * Bundles the token with the user profile so the frontend has everything
 * it needs to log the user in immediately, in one round trip.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private String token;
    private String tokenType; // always "Bearer" - included so the frontend doesn't hardcode it
    private UserResponse user;
}
