package com.phannaty.portfolio.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * Standardized error response shape returned for all API errors.
 *
 * Validation error example:
 * {
 *   "status": 422,
 *   "error": "Validation failed",
 *   "fields": {
 *     "email": "Email must be a valid email address",
 *     "message": "Message must be between 10 and 2000 characters"
 *   }
 * }
 *
 * Laravel equivalent: the default 422 response from Form Request validation.
 */
@Data
@Builder
public class ApiErrorResponse {
    private int status;
    private String error;
    private Map<String, String> fields;
}
