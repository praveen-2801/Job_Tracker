package com.Job_Tracker.job_tracker.service;

import com.Job_Tracker.job_tracker.dto.JobApplicationRequestDto;
import com.Job_Tracker.job_tracker.dto.JobApplicationResponseDto;
import com.Job_Tracker.job_tracker.entity.*;
import com.Job_Tracker.job_tracker.exception.ResourceNotFoundException;
import com.Job_Tracker.job_tracker.repository.CompanyRepository;
import com.Job_Tracker.job_tracker.repository.JobApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    private JobApplicationRepository applicationRepository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private JobApplicationService applicationService;

    private Company company;
    private JobApplication application;

    @BeforeEach
    void setUp() {
        company = new Company();
        company.setId(1L);
        company.setName("Acme Corp");

        application = new JobApplication();
        application.setId(1L);
        application.setCompany(company);
        application.setRoleTitle("Backend Developer");
        application.setStatus(ApplicationStatus.APPLIED);
        application.setAppliedDate(LocalDate.of(2026, 9, 1));
    }

    @Test
    void createSavesAndReturnsDto() {
        JobApplicationRequestDto dto = new JobApplicationRequestDto();
        dto.setCompanyId(1L);
        dto.setRoleTitle("Backend Developer");
        dto.setStatus(ApplicationStatus.APPLIED);
        dto.setAppliedDate(LocalDate.of(2026, 9, 1));

        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(applicationRepository.save(any(JobApplication.class))).thenReturn(application);

        JobApplicationResponseDto result = applicationService.create(dto);

        assertEquals("Acme Corp", result.getCompanyName());
        assertEquals("Backend Developer", result.getRoleTitle());
        verify(applicationRepository, times(1)).save(any(JobApplication.class));
    }

    @Test
    void createThrowsWhenCompanyNotFound() {
        JobApplicationRequestDto dto = new JobApplicationRequestDto();
        dto.setCompanyId(999L);

        when(companyRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> applicationService.create(dto));
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void getByIdReturnsDtoWhenFound() {
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        JobApplicationResponseDto result = applicationService.getById(1L);

        assertEquals("Backend Developer", result.getRoleTitle());
        assertEquals("Acme Corp", result.getCompanyName());
    }

    @Test
    void getByIdThrowsWhenNotFound() {
        when(applicationRepository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> applicationService.getById(42L));
    }

    @Test
    void deleteThrowsWhenNotFound() {
        when(applicationRepository.existsById(42L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> applicationService.delete(42L));
        verify(applicationRepository, never()).deleteById(any());
    }

    @Test
    void deleteCallsRepositoryWhenExists() {
        when(applicationRepository.existsById(1L)).thenReturn(true);

        applicationService.delete(1L);

        verify(applicationRepository, times(1)).deleteById(1L);
    }
}