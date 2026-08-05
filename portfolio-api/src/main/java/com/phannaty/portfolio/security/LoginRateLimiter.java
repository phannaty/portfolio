package com.phannaty.portfolio.security;

import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Rate limit for POST /api/v1/auth/login — 5 attempts per minute per client IP.
 *
 * Laravel equivalent: RateLimiter::attempt('login:'.$ip, 5, ...) in
 * Illuminate\Cache\RateLimiter.
 */
@Component
public class LoginRateLimiter {

    private final SlidingWindowRateLimiter limiter = new SlidingWindowRateLimiter(5, Duration.ofMinutes(1));

    public void checkAllowed(String key) {
        limiter.checkAllowed(key);
    }

    /** Call on successful login to clear this client's attempt count. */
    public void reset(String key) {
        limiter.reset(key);
    }
}
