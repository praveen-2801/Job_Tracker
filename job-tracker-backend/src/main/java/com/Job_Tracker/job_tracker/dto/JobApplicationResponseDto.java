package com.Job_Tracker.job_tracker.dto;
import com.Job_Tracker.job_tracker.entity.ApplicationStatus;
import lombok.Data;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class JobApplicationResponseDto {
    private Long id;
    private String companyName;
    private String roleTitle;
    private ApplicationStatus status;
    private LocalDate appliedDate;
    private String notes;

}
