package com.phannaty.portfolio.security;

import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Rate limit for POST /api/v1/contact — 3 submissions per minute per client
 * IP. This endpoint is public and unauthenticated, so it's an easy target
 * for spam/log-flooding without a limit.
 */
@Component
public class ContactRateLimiter {

    private final SlidingWindowRateLimiter limiter = new SlidingWindowRateLimiter(3, Duration.ofMinutes(1));

    public void checkAllowed(String key) {
        limiter.checkAllowed(key);
    }
}
