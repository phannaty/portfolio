package com.phannaty.portfolio.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

/**
 * Laravel equivalent: config/cors.php + HandleCors middleware
 *
 * Allows the Vue.js frontend (running on a different port/domain) to call the API.
 * Without this, browsers block cross-origin requests for security.
 *
 * @Value → reads from application.properties, like config('cors.allowed_origins')
 */
@Configuration
public class CorsConfig {

    @Value("${cors.allowed-origins:http://localhost:5173,http://localhost:3000}")
    private List<String> allowedOrigins;

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // Which frontend domains can call this API
        // Dev: http://localhost:5173 (Vite default port)
        // Prod: your real domain e.g. https://phannaty.com
        config.setAllowedOrigins(allowedOrigins);

        // Which HTTP methods are allowed
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));

        // Which headers the frontend can send (Authorization = JWT token)
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));

        // Allow the frontend to read response headers
        config.setExposedHeaders(List.of("Authorization"));

        // Allow cookies / auth headers (needed for JWT in Authorization header)
        config.setAllowCredentials(true);

        // Cache preflight response for 1 hour — reduces OPTIONS requests
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);

        return new CorsFilter(source);
    }
}
