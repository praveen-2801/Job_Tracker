package com.Job_Tracker.job_tracker.service;

import com.Job_Tracker.job_tracker.dto.JobApplicationRequestDto;
import com.Job_Tracker.job_tracker.dto.JobApplicationResponseDto;
import com.Job_Tracker.job_tracker.entity.*;
import com.Job_Tracker.job_tracker.exception.ResourceNotFoundException;
import com.Job_Tracker.job_tracker.repository.CompanyRepository;
import com.Job_Tracker.job_tracker.repository.InterviewRoundRepository;
import com.Job_Tracker.job_tracker.repository.JobApplicationRepository;
import com.Job_Tracker.job_tracker.security.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    private static final String USERNAME = "testuser";

    // One @Mock for every constructor parameter of JobApplicationService.
    // If you add a new dependency to the service later, add its @Mock here too.
    @Mock
    private JobApplicationRepository applicationRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private InterviewRoundRepository interviewRoundRepository;

    @Mock
    private CurrentUser currentUser;

    @Mock
    private User user;

    @InjectMocks
    private JobApplicationService applicationService;

    private Company company;
    private JobApplication application;

    @BeforeEach
    void setUp() {
        // Every test in this class reaches currentUser.username(), so one shared stub is safe
        // (strict mode only complains about stubs that a test never uses).
        when(currentUser.username()).thenReturn(USERNAME);

        company = new Company();
        company.setId(1L);
        company.setName("Acme Corp");

        application = new JobApplication();
        application.setId(1L);
        application.setCompany(company);
        application.setRoleTitle("Backend Developer");
        application.setStatus(ApplicationStatus.APPLIED);
        application.setAppliedDate(LocalDate.now());
    }

    @Test
    void createSavesAndReturnsDto() {
        JobApplicationRequestDto dto = new JobApplicationRequestDto();
        dto.setCompanyId(1L);
        dto.setRoleTitle("Backend Developer");
        dto.setStatus(ApplicationStatus.APPLIED);
        dto.setAppliedDate(LocalDate.now());   // the service only accepts today +/- 1 day

        when(companyRepository.findByIdAndUserUsername(1L, USERNAME)).thenReturn(Optional.of(company));
        when(currentUser.entity()).thenReturn(user);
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

        // Company lookup is scoped to the logged-in user, so "not found" also covers another user's company
        when(companyRepository.findByIdAndUserUsername(999L, USERNAME)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> applicationService.create(dto));
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void getByIdReturnsDtoWhenFound() {
        when(applicationRepository.findByIdAndUserUsername(1L, USERNAME)).thenReturn(Optional.of(application));

        JobApplicationResponseDto result = applicationService.getById(1L);

        assertEquals("Backend Developer", result.getRoleTitle());
        assertEquals("Acme Corp", result.getCompanyName());
    }

    @Test
    void getByIdThrowsWhenNotFound() {
        when(applicationRepository.findByIdAndUserUsername(42L, USERNAME)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> applicationService.getById(42L));
    }

    @Test
    void deleteThrowsWhenNotFound() {
        when(applicationRepository.findByIdAndUserUsername(42L, USERNAME)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> applicationService.delete(42L));

        // Nothing may be deleted when the application isn't found for this user
        verify(interviewRoundRepository, never()).deleteByApplicationId(anyLong());
        verify(applicationRepository, never()).delete(any());
    }

    @Test
    void deleteRemovesRoundsThenApplicationWhenOwned() {
        when(applicationRepository.findByIdAndUserUsername(1L, USERNAME)).thenReturn(Optional.of(application));

        applicationService.delete(1L);

        // Order matters: interview rounds point at the application, so they must go first
        var order = inOrder(interviewRoundRepository, applicationRepository);
        order.verify(interviewRoundRepository).deleteByApplicationId(1L);
        order.verify(applicationRepository).delete(application);
    }
}