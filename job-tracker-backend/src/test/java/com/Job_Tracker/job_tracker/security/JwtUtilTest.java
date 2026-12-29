package com.Job_Tracker.job_tracker.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    // Builds a Base64 secret of 32 bytes (256 bits), the minimum HS256 accepts
    private static String secretFrom(String thirtyTwoChars) {
        return Base64.getEncoder().encodeToString(thirtyTwoChars.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void tokenFromOneInstanceIsAcceptedByAnotherWithTheSameSecret() {
        // Simulates a restart: a brand-new JwtUtil must still accept old tokens
        String secret = secretFrom("0123456789abcdef0123456789abcdef");
        JwtUtil beforeRestart = new JwtUtil(secret, 30, new MockEnvironment());
        JwtUtil afterRestart = new JwtUtil(secret, 30, new MockEnvironment());

        String token = beforeRestart.generateToken("alice");

        assertTrue(afterRestart.isTokenValid(token));
        assertEquals("alice", afterRestart.extractUsername(token));
    }

    @Test
    void tokenSignedWithADifferentSecretIsRejected() {
        JwtUtil one = new JwtUtil(secretFrom("0123456789abcdef0123456789abcdef"), 30, new MockEnvironment());
        JwtUtil two = new JwtUtil(secretFrom("fedcba9876543210fedcba9876543210"), 30, new MockEnvironment());

        assertFalse(two.isTokenValid(one.generateToken("alice")));
    }

    @Test
    void prodProfileWithoutSecretRefusesToStart() {
        MockEnvironment prod = new MockEnvironment();
        prod.setActiveProfiles("prod");

        assertThrows(IllegalStateException.class, () -> new JwtUtil("", 30, prod));
    }
}