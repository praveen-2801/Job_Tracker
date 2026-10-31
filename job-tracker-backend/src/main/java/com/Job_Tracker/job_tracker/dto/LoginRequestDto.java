package com.Job_Tracker.job_tracker.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequestDto {
    private String username;
    private String password;
}