package com.phannaty.portfolio.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Laravel equivalent: app/Http/Requests/ContactRequest.php
 *
 * Validation annotations map directly to Laravel rules:
 *   @NotBlank       → 'required'
 *   @Email          → 'email'
 *   @Size(min, max) → 'min:x|max:x'
 *
 * These are checked automatically when you put @Valid on the
 * controller method parameter. If validation fails, Spring throws
 * MethodArgumentNotValidException — which our GlobalExceptionHandler catches.
 */
@Data
public class ContactRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    private String email;

    @NotBlank(message = "Message is required")
    @Size(min = 10, max = 2000, message = "Message must be between 10 and 2000 characters")
    private String message;
}
