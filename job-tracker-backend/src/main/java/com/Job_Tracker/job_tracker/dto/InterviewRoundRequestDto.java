package com.Job_Tracker.job_tracker.dto;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class InterviewRoundRequestDto {

    @NotNull(message = "Application ID is required")
    private long applicationId;

    @NotNull(message = "Round type is required")
    private String roundType;

    private LocalDate scheduledDate;

    private String outcome;
}
