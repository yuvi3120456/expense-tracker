package com.expensetracker.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Centralized CORS policy so the React (Vite) frontend can call this API.
 *
 * Exposes a CorsConfigurationSource bean rather than implementing
 * WebMvcConfigurer.addCorsMappings(): now that Spring Security is active,
 * its filter chain runs in front of the DispatcherServlet for every request,
 * so CORS must be applied at the security layer via SecurityConfig's
 * .cors(cors -> cors.configurationSource(...)) - Spring Security auto-discovers
 * this exact bean type for that purpose.
 */
@Configuration
public class CorsConfig {

    // Comma-separated list of allowed origins, injected from application.yml / env var.
    // Default covers the standard Vite dev server port.
    @Value("${cors.allowed-origins:http://localhost:5173}")
    private String allowedOrigins;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}
