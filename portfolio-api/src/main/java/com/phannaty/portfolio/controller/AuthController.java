package com.phannaty.portfolio.controller;

import com.phannaty.portfolio.dto.LoginRequest;
import com.phannaty.portfolio.dto.LoginResponse;
import com.phannaty.portfolio.security.ClientIpResolver;
import com.phannaty.portfolio.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * POST /api/v1/auth/login
     * Body: { "username": "admin", "password": "<your password>" }
     *
     * Returns: { "token": "eyJ...", "type": "Bearer", "username": "admin" }
     *
     * Rate-limited per client IP (see LoginRateLimiter) to slow down brute force.
     *
     * Laravel equivalent:
     *   Route::post('/login', [AuthController::class, 'login'])->middleware('throttle:5,1');
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                               HttpServletRequest httpRequest) {
        return ResponseEntity.ok(authService.login(request, ClientIpResolver.resolve(httpRequest)));
    }
}
