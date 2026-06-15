package com.phannaty.portfolio.security;

import com.phannaty.portfolio.service.AdminUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Laravel equivalent: a Middleware class added to $routeMiddleware in Kernel.php.
 *
 * OncePerRequestFilter → runs exactly once per HTTP request (guaranteed by Spring).
 *
 * The filter does:
 *   1. Read Authorization header → extract "Bearer <token>"
 *   2. Validate the token with JwtUtil
 *   3. Load the user from DB (by username in the token)
 *   4. Set the user in SecurityContextHolder (like Auth::setUser($user) in Laravel)
 *   5. Call filterChain.doFilter() → pass the request to the next filter/controller
 *
 * If step 2 fails (invalid/missing token), we do nothing — SecurityConfig will
 * then reject the request with 401 if the route requires authentication.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final AdminUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Step 1: Read the Authorization header
        // Laravel equivalent: $request->bearerToken()
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // No token — pass through. SecurityConfig will reject protected routes.
            filterChain.doFilter(request, response);
            return;
        }

        // Step 2: Extract the token (strip "Bearer " prefix)
        String token = authHeader.substring(7);

        // Step 3: Validate and extract username
        if (!jwtUtil.validateToken(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        String username = jwtUtil.extractUsername(token);

        // Step 4: Only set auth if not already authenticated
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Load the full user from DB
            // Laravel equivalent: Auth::setUser(User::where('username', $username)->first())
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // Create the authentication token and register it in the security context
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        // Step 5: Continue to the next filter or controller
        filterChain.doFilter(request, response);
    }
}
