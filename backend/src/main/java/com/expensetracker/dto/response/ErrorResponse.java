package com.expensetracker.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standard error response shape returned by GlobalExceptionHandler for every
 * failure case. Keeping one consistent shape means the frontend only needs
 * one error-parsing code path.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // omit null fields (e.g. validationErrors) from the JSON output
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;       // short reason phrase, e.g. "Conflict"
    private String message;     // human-readable detail
    private String path;        // request URI that triggered the error

    // Populated only for @Valid field-level validation failures: field name -> message
    private Map<String, String> validationErrors;
}
