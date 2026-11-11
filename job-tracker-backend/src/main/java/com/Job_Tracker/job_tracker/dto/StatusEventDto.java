package com.Job_Tracker.job_tracker.dto;

import com.Job_Tracker.job_tracker.entity.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class StatusEventDto {
    private ApplicationStatus status;
    private LocalDate date;
}