package com.Job_Tracker.job_tracker.exception;

import com.Job_Tracker.job_tracker.controller.AuthController;
import com.Job_Tracker.job_tracker.dto.AuthErrorResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestControllerAdvice(assignableTypes = AuthController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AuthExceptionHandler {

    @ExceptionHandler(RegistrationValidationException.class)
    public ResponseEntity<AuthErrorResponse> handleValidation(RegistrationValidationException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), ex.getFieldErrors());   // 400
    }

    @ExceptionHandler(DuplicateUserException.class)
    public ResponseEntity<AuthErrorResponse> handleDuplicate(DuplicateUserException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), ex.getFieldErrors());      // 409
    }

    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<AuthErrorResponse> handleLocked(AccountLockedException ex) {
        return build(HttpStatus.LOCKED, ex.getMessage(), Map.of());                   // 423
    }

    // BadCredentialsException and every other login failure from Spring Security
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<AuthErrorResponse> handleAuthFailure(AuthenticationException ex) {
        return build(HttpStatus.UNAUTHORIZED, "Invalid username or password", Map.of()); // 401
    }

    private ResponseEntity<AuthErrorResponse> build(HttpStatus status, String message,
                                                    Map<String, List<String>> fieldErrors) {
        return ResponseEntity.status(status).body(new AuthErrorResponse(
                LocalDateTime.now(), status.value(), status.getReasonPhrase(), message, fieldErrors));
    }
}