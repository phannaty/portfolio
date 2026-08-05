package com.phannaty.portfolio.security;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Resolves the originating client IP, used as the rate-limit key for public
 * endpoints (login, contact).
 */
public final class ClientIpResolver {

    private ClientIpResolver() {}

    // nginx sets X-Forwarded-For (see deploy/nginx.conf) — fall back to the socket address in dev.
    public static String resolve(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
