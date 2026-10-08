package com.Job_Tracker.job_tracker.dto;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CompanyResponseDto {
    private Long id;
    private String name;
    private String website;
}
