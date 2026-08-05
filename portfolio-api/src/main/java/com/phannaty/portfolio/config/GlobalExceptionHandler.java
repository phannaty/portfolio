package com.phannaty.portfolio.config;

import com.phannaty.portfolio.dto.ApiErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Laravel equivalent: app/Exceptions/Handler.php
 *
 * @RestControllerAdvice → intercepts exceptions thrown by any @RestController.
 * @ExceptionHandler     → handles a specific exception type.
 *
 * Without this class, Spring Boot returns a generic HTML error page.
 * With this class, all errors return clean JSON — essential for REST APIs.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles @Valid validation failures.
     * Triggered when a @RequestBody fails its constraint annotations.
     *
     * Laravel equivalent: the automatic 422 response when Form Request rules fail.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {

        // Collect all field errors into a Map<fieldName, errorMessage>
        // Laravel equivalent: $errors->getMessages()
        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage(),
                        (existing, duplicate) -> existing   // keep first error per field
                ));

        ApiErrorResponse response = ApiErrorResponse.builder()
                .status(HttpStatus.UNPROCESSABLE_ENTITY.value())  // 422
                .error("Validation failed")
                .fields(fieldErrors)
                .build();

        return ResponseEntity.unprocessableEntity().body(response);
    }

    /**
     * Handles wrong username or password on login.
     * Laravel equivalent: Auth::attempt() returning false → return back()->withErrors(['email' => '...'])
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentials(BadCredentialsException ex) {

        ApiErrorResponse response = ApiErrorResponse.builder()
                .status(HttpStatus.UNAUTHORIZED.value())  // 401
                .error("Invalid username or password")
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    /**
     * Handles 404 / 403 thrown via ResponseStatusException.
     * Laravel equivalent: abort(404, 'Not found')
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleResponseStatus(ResponseStatusException ex) {

        ApiErrorResponse response = ApiErrorResponse.builder()
                .status(ex.getStatusCode().value())
                .error(ex.getReason())
                .build();

        return ResponseEntity.status(ex.getStatusCode()).body(response);
    }

    /**
     * Catch-all for any unhandled exception.
     * Laravel equivalent: the 500 handler in Handler.php.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericError(Exception ex) {

        // Never swallow this silently — this is the only place an unexpected
        // server error is visible. Laravel equivalent: the automatic entry
        // Handler.php writes to storage/logs/laravel.log before rendering.
        log.error("Unhandled exception", ex);

        ApiErrorResponse response = ApiErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())  // 500
                .error("An unexpected error occurred")
                .build();

        return ResponseEntity.internalServerError().body(response);
    }
}
