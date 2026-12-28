package com.phannaty.portfolio.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT utility — handles token generation and validation.
 *
 * Laravel equivalent: the logic inside JWTGuard (Tymon JWT) or Sanctum's token checks.
 *
 * @Component → registers this as a Spring Bean so it can be @Autowired anywhere.
 * @Value("${jwt.secret}") → reads from application.properties (like config('jwt.secret'))
 */
@Component
public class JwtUtil {

    private final SecretKey signingKey;
    private final long expirationMs;

    /**
     * A blank secret (the dev default) gives a random key, so no working key is
     * ever kept in the code. Tokens then stop being valid when the app restarts.
     */
    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.expiration-ms}") long expirationMs) {
        this.signingKey = secret.isBlank()
                ? Jwts.SIG.HS256.key().build()
                : Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    /**
     * Creates a signed JWT token for the given username.
     * Laravel equivalent: JWTAuth::fromUser($user) or auth()->login($user)
     */
    public String generateToken(String username) {
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(signingKey)
                .compact();
    }

    /**
     * Extracts the username (subject) from a token.
     * Laravel equivalent: auth()->user()->username
     */
    public String extractUsername(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    /**
     * Returns true if the token signature is valid and not expired.
     * Laravel equivalent: Auth::guard('api')->check()
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
