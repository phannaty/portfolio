package com.phannaty.portfolio.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Laravel equivalent: $request->only('username', 'password')
 */
@Data
public class LoginRequest {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;
}
