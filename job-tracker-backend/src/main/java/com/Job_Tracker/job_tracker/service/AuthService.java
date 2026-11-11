package com.Job_Tracker.job_tracker.service;

import com.Job_Tracker.job_tracker.dto.AuthResponseDto;
import com.Job_Tracker.job_tracker.dto.LoginRequestDto;
import com.Job_Tracker.job_tracker.dto.RegisterRequestDto;
import com.Job_Tracker.job_tracker.entity.User;
import com.Job_Tracker.job_tracker.exception.AccountLockedException;
import com.Job_Tracker.job_tracker.exception.DuplicateUserException;
import com.Job_Tracker.job_tracker.exception.RegistrationValidationException;
import com.Job_Tracker.job_tracker.repository.UserRepository;
import com.Job_Tracker.job_tracker.security.JwtUtil;
import com.Job_Tracker.job_tracker.validator.PasswordPolicyValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.Job_Tracker.job_tracker.service.DefaultCompanyService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final long LOCK_MINUTES = 15;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final PasswordPolicyValidator passwordPolicyValidator;
    private final DefaultCompanyService defaultCompanyService;

    // ========================= REGISTRATION =========================

    public AuthResponseDto register(RegisterRequestDto dto) {

        // 1. Normalize input (trim whitespace, lowercase the email)
        String username = clean(dto.getUsername());
        String email = clean(dto.getEmail()).toLowerCase();
        String password = dto.getPassword() == null ? "" : dto.getPassword();
        String confirmPassword = dto.getConfirmPassword() == null ? "" : dto.getConfirmPassword();

        // 2. Validate business rules (collect every problem, not just the first)
        Map<String, List<String>> errors = new LinkedHashMap<>();
        validateUsername(username, errors);
        validateEmail(email, errors);
        validatePassword(password, confirmPassword, username, errors);
        if (!errors.isEmpty()) {
            throw new RegistrationValidationException(errors);
        }

        // 3. Check whether the username / email already exist
        Map<String, List<String>> duplicates = new LinkedHashMap<>();
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            addError(duplicates, "username", "This username is already taken");
        }
        if (userRepository.existsByEmail(email)) {
            addError(duplicates, "email", "An account with this email already exists");
        }
        if (!duplicates.isEmpty()) {
            throw new DuplicateUserException("Account already exists", duplicates);
        }

        // 4. Hash the password and 5. create the user entity
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("USER");

        // 6. Save through the repository. The database unique constraint is the final safety net
        try {
            userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateUserException("Username or email is already registered", Map.of());
        }

        // 7. Give the new user the well-known companies. A failure here must not break registration;
        //    the startup sync adds anything that was missed.
        try {
            defaultCompanyService.ensureDefaultsFor(user);
        } catch (RuntimeException ex) {
            log.warn("Could not add default companies for {}", user.getUsername(), ex);
        }

        return new AuthResponseDto(jwtUtil.generateToken(user.getUsername()));
    }

    private void validateUsername(String username, Map<String, List<String>> errors) {
        if (username.isEmpty()) {
            addError(errors, "username", "Username is required");
            return;
        }
        if (username.length() < 3 || username.length() > 30) {
            addError(errors, "username", "Username must be between 3 and 30 characters");
        }
        if (!username.matches("^[A-Za-z0-9_]*$")) {
            addError(errors, "username", "Only letters, digits and underscores are allowed");
        }
    }

    private void validateEmail(String email, Map<String, List<String>> errors) {
        if (email.isEmpty()) {
            addError(errors, "email", "Email is required");
            return;
        }
        if (email.length() > 254 || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            addError(errors, "email", "Please provide a valid email address");
        }
    }

    private void validatePassword(String password, String confirmPassword, String username,
                                  Map<String, List<String>> errors) {
        for (String violation : passwordPolicyValidator.validate(password, username)) {
            addError(errors, "password", violation);
        }
        if (!password.equals(confirmPassword)) {
            addError(errors, "confirmPassword", "Passwords do not match");
        }
    }

    // ============================= LOGIN =============================
    // Deliberately NOT @Transactional (see the note below the code).

    public AuthResponseDto login(LoginRequestDto dto) {
        String username = clean(dto.getUsername());
        String password = dto.getPassword() == null ? "" : dto.getPassword();

        if (username.isEmpty() || password.isEmpty()) {
            throw new BadCredentialsException("Invalid username or password");
        }

        // 1. Unknown username gets the same generic error as a wrong password
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        // 2. Is the account currently locked?
        if (isLocked(user)) {
            throw new AccountLockedException(lockedMessage(user));
        }

        // 3. A lock that has expired gives the user a fresh set of attempts
        if (user.getLockedUntil() != null) {
            user.setLockedUntil(null);
            user.setFailedLoginAttempts(0);
            userRepository.save(user);
        }

        // 4. Verify the password through Spring Security
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));
        } catch (BadCredentialsException ex) {
            registerFailedAttempt(user);
            if (isLocked(user)) {
                throw new AccountLockedException(lockedMessage(user));
            }
            throw ex;
        }

        // 5. Success: clear the failure counter and issue the token
        if (user.getFailedLoginAttempts() > 0) {
            user.setFailedLoginAttempts(0);
            userRepository.save(user);
        }
        return new AuthResponseDto(jwtUtil.generateToken(user.getUsername()));
    }

    private void registerFailedAttempt(User user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            user.setLockedUntil(LocalDateTime.now().plusMinutes(LOCK_MINUTES));
            user.setFailedLoginAttempts(0);
        } else {
            user.setFailedLoginAttempts(attempts);
        }
        userRepository.save(user);
    }

    private boolean isLocked(User user) {
        return user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now());
    }

    private String lockedMessage(User user) {
        long minutes = Duration.between(LocalDateTime.now(), user.getLockedUntil()).toMinutes() + 1;
        return "Too many failed attempts. Your account is locked. Try again in "
                + minutes + " minute(s).";
    }

    // ============================ HELPERS ============================

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private void addError(Map<String, List<String>> errors, String field, String message) {
        errors.computeIfAbsent(field, k -> new ArrayList<>()).add(message);
    }
}