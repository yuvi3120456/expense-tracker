package com.expensetracker.exception;

/**
 * Thrown when a requested resource (user, expense) doesn't exist - or, for an
 * expense, doesn't belong to the requesting user. We intentionally don't
 * distinguish "doesn't exist" from "belongs to someone else": revealing that
 * difference would let one user probe for the existence of another user's data.
 * Mapped to HTTP 404 Not Found by GlobalExceptionHandler.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
