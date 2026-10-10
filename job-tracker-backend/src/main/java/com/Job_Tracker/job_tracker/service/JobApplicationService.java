package com.Job_Tracker.job_tracker.service;


import com.Job_Tracker.job_tracker.dto.JobApplicationResponseDto;
import com.Job_Tracker.job_tracker.dto.JobApplicationRequestDto;
import com.Job_Tracker.job_tracker.dto.JobApplicationUpdateRequestDto;
import com.Job_Tracker.job_tracker.entity.*;
import com.Job_Tracker.job_tracker.exception.InvalidStatusTransitionException;
import com.Job_Tracker.job_tracker.exception.ResourceNotFoundException;
import com.Job_Tracker.job_tracker.repository.CompanyRepository;
import com.Job_Tracker.job_tracker.repository.JobApplicationRepository;
import jakarta.validation.constraints.Null;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final CompanyRepository companyRepository;

    public JobApplicationResponseDto create(JobApplicationRequestDto dto) {
        Company company = companyRepository.findById(dto.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + dto.getCompanyId()));
        if (dto.getStatus() != ApplicationStatus.APPLIED) {
            throw new InvalidStatusTransitionException("New applications must start with the Applied status");
        }
        JobApplication application = new JobApplication();
        application.setCompany(company);
        application.setRoleTitle(dto.getRoleTitle());
        application.setStatus(dto.getStatus());
        application.setAppliedDate(dto.getAppliedDate());
        application.setNotes(dto.getNotes());

        JobApplication saved = applicationRepository.save(application);
        return toResponseDto(saved);
    }

    public JobApplicationResponseDto getById(Long id) {
        JobApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
        return toResponseDto(application);
    }

    public Page<JobApplicationResponseDto> getAll(ApplicationStatus status, Pageable pageable) {
        Page<JobApplication> applications;

        if(status != null){
            applications = applicationRepository.findByStatus(status, pageable);
        }
        else {
            applications = applicationRepository.findAll(pageable);
        }

        return applications.map(this::toResponseDto);
    }

    public JobApplicationResponseDto update(Long id, JobApplicationUpdateRequestDto dto) {
        JobApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));

        ApplicationStatus current = application.getStatus();
        if (dto.getStatus() != current && !application.canTransitionTo(dto.getStatus())) {
            throw new InvalidStatusTransitionException(
                    "Cannot change status from " + current + " to " + dto.getStatus());
        }

        // The company is intentionally never touched here.
        application.setRoleTitle(dto.getRoleTitle());
        application.setStatus(dto.getStatus());
        application.setAppliedDate(dto.getAppliedDate());
        application.setNotes(dto.getNotes());

        return toResponseDto(applicationRepository.save(application));
    }

    public void delete(Long id) {
        if (!applicationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Application not found: " + id);
        }
        applicationRepository.deleteById(id);
    }

    private JobApplicationResponseDto toResponseDto(JobApplication application) {
        return new JobApplicationResponseDto(
                application.getId(),
                application.getCompany().getName(),
                application.getRoleTitle(),
                application.getStatus(),
                application.getAppliedDate(),
                application.getNotes()
        );
    }
}
