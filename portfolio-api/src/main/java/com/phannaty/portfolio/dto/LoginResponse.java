package com.phannaty.portfolio.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Laravel equivalent: return response()->json(['token' => $token, 'type' => 'Bearer'])
 */
@Data
@Builder
public class LoginResponse {
    private String token;
    private String type;       // always "Bearer"
    private String username;
}
