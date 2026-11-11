package com.Job_Tracker.job_tracker.security;

import com.Job_Tracker.job_tracker.entity.User;
import com.Job_Tracker.job_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final UserRepository userRepository;

    /** Username of the logged-in user, taken from the validated JWT. */
    public String username() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new AuthenticationCredentialsNotFoundException("Not authenticated");
        }
        return auth.getName();
    }

    /** The logged-in user as an entity, used when a new record needs an owner. */
    public User entity() {
        return userRepository.findByUsername(username())
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("User not found"));
    }
}