package com.Job_Tracker.job_tracker.dto;

import com.Job_Tracker.job_tracker.entity.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class JobApplicationRequestDto {

    @NotNull(message = "Company id is required")
    private Long companyId;

    @NotBlank(message = "Role title is required")
    private String roleTitle;

    @NotNull(message = "Status is required")
    private ApplicationStatus status;

    private LocalDate appliedDate;
    private String notes;

}
