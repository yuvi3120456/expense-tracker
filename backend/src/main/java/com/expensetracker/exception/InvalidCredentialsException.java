package com.expensetracker.exception;

/**
 * Thrown when login credentials don't match any user.
 * Mapped to HTTP 401 Unauthorized by GlobalExceptionHandler.
 *
 * Note: we use the SAME message ("Invalid email or password") whether the
 * email doesn't exist OR the password is wrong. Revealing which one would let
 * an attacker enumerate which emails are registered - a real security leak.
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
