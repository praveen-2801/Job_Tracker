package com.Job_Tracker.job_tracker.controller;

import com.Job_Tracker.job_tracker.dto.JobApplicationRequestDto;
import com.Job_Tracker.job_tracker.dto.JobApplicationResponseDto;
import com.Job_Tracker.job_tracker.entity.ApplicationStatus;
import com.Job_Tracker.job_tracker.exception.ResourceNotFoundException;
import com.Job_Tracker.job_tracker.security.CustomUserDetailsService;
import com.Job_Tracker.job_tracker.security.JwtUtil;
import com.Job_Tracker.job_tracker.security.SecurityConfig;
import com.Job_Tracker.job_tracker.service.JobApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JobApplicationController.class)
@Import(SecurityConfig.class)
class JobApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @MockitoBean
    private JobApplicationService applicationService;

    // Dependencies of the real JwtAuthFilter, mocked so the filter itself can load
    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser
    void getByIdReturns200WhenFound() throws Exception {
        JobApplicationResponseDto responseDto = new JobApplicationResponseDto(
                1L, "Acme Corp", "Backend Developer",
                ApplicationStatus.APPLIED, LocalDate.of(2026, 9, 1), "notes"
        );
        when(applicationService.getById(1L)).thenReturn(responseDto);

        mockMvc.perform(get("/api/applications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Acme Corp"))
                .andExpect(jsonPath("$.roleTitle").value("Backend Developer"));
    }

    @Test
    @WithMockUser
    void getByIdReturns404WhenNotFound() throws Exception {
        when(applicationService.getById(999L))
                .thenThrow(new ResourceNotFoundException("Application not found: 999"));

        mockMvc.perform(get("/api/applications/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void createReturns201WithValidBody() throws Exception {
        JobApplicationRequestDto request = new JobApplicationRequestDto();
        request.setCompanyId(1L);
        request.setRoleTitle("Backend Developer");
        request.setStatus(ApplicationStatus.APPLIED);
        request.setAppliedDate(LocalDate.of(2026, 9, 1));

        JobApplicationResponseDto response = new JobApplicationResponseDto(
                1L, "Acme Corp", "Backend Developer",
                ApplicationStatus.APPLIED, LocalDate.of(2026, 9, 1), null
        );
        when(applicationService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser
    void createReturns400WhenRoleTitleMissing() throws Exception {
        JobApplicationRequestDto request = new JobApplicationRequestDto();
        request.setCompanyId(1L);
        request.setStatus(ApplicationStatus.APPLIED);

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void deleteReturns204WhenSuccessful() throws Exception {
        doNothing().when(applicationService).delete(1L);

        mockMvc.perform(delete("/api/applications/1"))
                .andExpect(status().isNoContent());

        verify(applicationService, times(1)).delete(1L);
    }

    @Test
    void unauthenticatedRequestReturns401() throws Exception {
        mockMvc.perform(get("/api/applications/1"))
                .andExpect(status().isUnauthorized());
    }
}