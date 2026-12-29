package com.Job_Tracker.job_tracker.validator;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class PasswordPolicyValidator {

    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 64;

    private static final Set<String> COMMON_PASSWORDS = Set.of(
            "password", "password1", "password123", "12345678", "123456789",
            "qwerty123", "admin123", "welcome1", "letmein123", "iloveyou1"
    );

    /** Returns every rule the password breaks. An empty list means the password is acceptable. */
    public List<String> validate(String password, String username) {
        List<String> violations = new ArrayList<>();

        if (password == null || password.isEmpty()) {
            violations.add("Password is required");
            return violations;
        }
        if (password.length() < MIN_LENGTH) {
            violations.add("Must be at least " + MIN_LENGTH + " characters long");
        }
        if (password.length() > MAX_LENGTH) {
            violations.add("Must be at most " + MAX_LENGTH + " characters long");
        }
        if (!password.matches(".*[A-Z].*")) {
            violations.add("Must contain at least one uppercase letter");
        }
        if (!password.matches(".*[a-z].*")) {
            violations.add("Must contain at least one lowercase letter");
        }
        if (!password.matches(".*\\d.*")) {
            violations.add("Must contain at least one digit");
        }
        if (!password.matches(".*[^A-Za-z0-9].*")) {
            violations.add("Must contain at least one special character");
        }
        if (password.matches(".*\\s.*")) {
            violations.add("Must not contain spaces");
        }
        if (username != null && !username.isBlank()
                && password.toLowerCase().contains(username.toLowerCase())) {
            violations.add("Must not contain your username");
        }
        if (COMMON_PASSWORDS.contains(password.toLowerCase())) {
            violations.add("This password is too common");
        }
        return violations;
    }
}