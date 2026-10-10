package com.Job_Tracker.job_tracker.controller;

import com.Job_Tracker.job_tracker.dto.AuthResponseDto;
import com.Job_Tracker.job_tracker.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/session")
@RequiredArgsConstructor
public class SessionController {

    private final JwtUtil jwtUtil;

    // Requires a valid token (falls under anyRequest().authenticated()),
    // so an expired token can never be renewed.
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDto> refresh(Principal principal) {
        return ResponseEntity.ok(new AuthResponseDto(jwtUtil.generateToken(principal.getName())));
    }
}