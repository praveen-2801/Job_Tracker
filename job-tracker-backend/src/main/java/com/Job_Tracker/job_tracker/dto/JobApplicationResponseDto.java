package com.Job_Tracker.job_tracker.dto;

import com.Job_Tracker.job_tracker.entity.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
@AllArgsConstructor
public class JobApplicationResponseDto {

    private Long id;
    private String companyName;
    private String roleTitle;
    private ApplicationStatus status;
    private LocalDate appliedDate;
    private LocalDate statusDate;          // date of the current stage
    private String notes;
    private List<StatusEventDto> history;  // the full journey, oldest first

    // Older form without the journey, kept so existing code and tests still compile.
    public JobApplicationResponseDto(Long id, String companyName, String roleTitle,
                                     ApplicationStatus status, LocalDate appliedDate, String notes) {
        this(id, companyName, roleTitle, status, appliedDate, appliedDate, notes, List.of());
    }
}