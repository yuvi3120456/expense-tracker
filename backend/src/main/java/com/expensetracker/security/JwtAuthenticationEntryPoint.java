package com.expensetracker.security;

import com.expensetracker.dto.response.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Triggered when an unauthenticated request hits a protected endpoint
 * (missing, malformed, or expired token). Without this, Spring Security's
 * default behavior returns a bare 401 with no body - this keeps the response
 * shape consistent with GlobalExceptionHandler's ErrorResponse.
 *
 * Note: exceptions thrown inside the security filter chain never reach
 * @RestControllerAdvice - that's exactly why this class exists as a separate
 * mechanism rather than just another @ExceptionHandler method.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    // Injecting Spring Boot's auto-configured ObjectMapper (already wired with
    // the JavaTimeModule for LocalDateTime) rather than `new ObjectMapper()`,
    // which would lack that configuration.
    private final ObjectMapper objectMapper;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");

        ErrorResponse body = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.UNAUTHORIZED.value())
                .error(HttpStatus.UNAUTHORIZED.getReasonPhrase())
                .message("Authentication required. Please provide a valid Bearer token.")
                .path(request.getRequestURI())
                .build();

        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
