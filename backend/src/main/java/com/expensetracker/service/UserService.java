package com.expensetracker.service;

import com.expensetracker.dto.request.LoginRequest;
import com.expensetracker.dto.request.RegisterRequest;
import com.expensetracker.dto.response.UserResponse;

public interface UserService {

    /**
     * Registers a new user.
     * @throws com.expensetracker.exception.DuplicateResourceException if the email is already taken
     */
    UserResponse registerUser(RegisterRequest request);

    /**
     * Authenticates a user by email + password.
     * @throws com.expensetracker.exception.InvalidCredentialsException if credentials don't match
     */
    UserResponse loginUser(LoginRequest request);
}
