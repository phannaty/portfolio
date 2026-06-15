package com.phannaty.portfolio.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.phannaty.portfolio.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Called by Spring Security when a request hits a protected route with no token.
 * Without this, Spring returns an empty 401 with no body.
 * With this, we return a proper JSON error response.
 *
 * Laravel equivalent: the 401 response from auth:sanctum when no token is provided.
 */
@Component
public class JwtAuthEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        ApiErrorResponse error = ApiErrorResponse.builder()
                .status(HttpStatus.UNAUTHORIZED.value())
                .error("Unauthorized — provide a valid Bearer token")
                .build();

        response.getWriter().write(objectMapper.writeValueAsString(error));
    }
}
