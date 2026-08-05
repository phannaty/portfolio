package com.phannaty.portfolio.security;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * In-memory sliding-window rate limiter, keyed by an arbitrary string
 * (client IP, username, etc).
 *
 * Single-instance only — fine for this app's deployment (one Spring Boot
 * process behind nginx). If this ever runs multiple instances, move the
 * counters to Redis instead.
 *
 * Not a Spring bean itself — wrap it in a @Component per use case (see
 * LoginRateLimiter, ContactRateLimiter) so each gets its own counters and
 * its own limit/window.
 */
public class SlidingWindowRateLimiter {

    private final int maxAttempts;
    private final Duration window;
    private final Map<String, Queue<Instant>> attemptsByKey = new ConcurrentHashMap<>();

    public SlidingWindowRateLimiter(int maxAttempts, Duration window) {
        this.maxAttempts = maxAttempts;
        this.window = window;
    }

    /**
     * Records an attempt for this key and throws 429 if the key has already
     * hit the limit within the current window.
     */
    public void checkAllowed(String key) {
        Queue<Instant> timestamps = attemptsByKey.computeIfAbsent(key, k -> new ConcurrentLinkedQueue<>());
        Instant windowStart = Instant.now().minus(window);

        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peek().isBefore(windowStart)) {
                timestamps.poll();
            }
            if (timestamps.size() >= maxAttempts) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                        "Too many requests. Please try again in a minute.");
            }
            timestamps.add(Instant.now());
        }
    }

    /** Clears the window for this key. */
    public void reset(String key) {
        attemptsByKey.remove(key);
    }
}
