package com.phannaty.portfolio.config;

import com.phannaty.portfolio.security.JwtAuthEntryPoint;
import com.phannaty.portfolio.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Laravel equivalent: app/Http/Kernel.php + config/auth.php combined.
 *
 * Key concepts added in Phase 4:
 *
 * PasswordEncoder (BCrypt)
 *   Laravel equivalent: Hash::make($password) / Hash::check($password, $hash)
 *   BCrypt is the same algorithm Laravel uses by default.
 *
 * AuthenticationManager
 *   The entry point for verifying credentials.
 *   Laravel equivalent: Auth::attempt()
 *
 * DaoAuthenticationProvider
 *   Wires together: UserDetailsService (loads user) + PasswordEncoder (checks hash)
 *   Laravel does this automatically; Spring Boot requires explicit wiring.
 *
 * SessionCreationPolicy.STATELESS
 *   No server-side sessions — every request must carry a JWT token.
 *   Laravel equivalent: 'driver' => 'token' in config/auth.php guards.
 *
 * addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
 *   Inserts our JWT filter into the filter chain before Spring's default login filter.
 *   Laravel equivalent: adding middleware to the $routeMiddleware stack.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthEntryPoint jwtAuthEntryPoint;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))

            // Return JSON 401 instead of empty response when no token is provided
            .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthEntryPoint))

            // Stateless — no session cookies, every request must send the JWT
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth
                // ── Public routes ────────────────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/contact").permitAll()
                .requestMatchers("/h2-console/**", "/actuator/**").permitAll()

                // ── Protected routes ─────────────────────────────────────────
                // POST, PUT, DELETE require a valid JWT token
                .anyRequest().authenticated()
            )

            // Insert our JWT filter before Spring's built-in login filter
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * BCrypt password encoder.
     * Laravel equivalent: Hash::make() uses BCrypt by default — same algorithm.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Exposes the AuthenticationManager as a Bean so AuthService can inject it.
     * Laravel equivalent: the Auth facade — available everywhere without wiring.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
