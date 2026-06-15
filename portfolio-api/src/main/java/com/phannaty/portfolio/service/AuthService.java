package com.phannaty.portfolio.service;

import com.phannaty.portfolio.dto.LoginRequest;
import com.phannaty.portfolio.dto.LoginResponse;
import com.phannaty.portfolio.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

/**
 * Laravel equivalent:
 *   if (Auth::attempt(['username' => $username, 'password' => $password])) {
 *       $token = auth()->user()->createToken('api')->plainTextToken;
 *   }
 *
 * AuthenticationManager.authenticate() does two things:
 *   1. Calls AdminUserDetailsService.loadUserByUsername() to fetch the user
 *   2. Compares the provided password against the stored BCrypt hash
 * If either fails, it throws BadCredentialsException → 401.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {

        // Throws BadCredentialsException if username or password is wrong
        // Laravel equivalent: Auth::attempt(['username' => ..., 'password' => ...])
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        // Credentials are valid — generate a JWT token
        String token = jwtUtil.generateToken(request.getUsername());

        return LoginResponse.builder()
                .token(token)
                .type("Bearer")
                .username(request.getUsername())
                .build();
    }
}
