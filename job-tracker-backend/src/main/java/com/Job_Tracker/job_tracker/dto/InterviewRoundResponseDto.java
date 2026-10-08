package com.Job_Tracker.job_tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class InterviewRoundResponseDto {
    private long id;

    private long applicationId;
    private String roleTitle;
    private String roundType;

    private LocalDate scheduledDate;

    private String outcome;

}
