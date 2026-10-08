package com.Job_Tracker.job_tracker.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CompanyRequestDto {

    @NotBlank(message = "Company name is required")
    private String name;
    private String website;
}
